package com.umair.app.student_courses;

import java.util.concurrent.Callable;
import javax.swing.SwingUtilities;
import java.awt.EventQueue;
import java.util.logging.Level;
import java.util.logging.Logger;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import com.mongodb.MongoClient;
import com.mongodb.ServerAddress;
import com.umair.app.student_courses.controller.RegistrationController;
import com.umair.app.student_courses.view.swing.RegistrationSwingView;
import picocli.CommandLine;
import picocli.CommandLine.Command;
import picocli.CommandLine.Option;

@Command(name = "student-courses", mixinStandardHelpOptions = true)
public class StudentCoursesSwingApp implements Callable<Void> {

	@Option(names = "--mongo-host", description = "MongoDB host address")
	private String mongoHost = "localhost";

	@Option(names = "--mongo-port", description = "MongoDB host port")
	private int mongoPort = 27017;

	@Option(names = "--db-name", description = "Database name")
	private String databaseName = "student_courses";

	@Option(names = "--students-collection", description = "Students collection name")
	private String studentCollection = "students";

	@Option(names = "--courses-collection", description = "Courses collection name")
	private String courseCollection = "courses";

	@Option(names = "--registrations-collection", description = "Registrations collection name")
	private String registrationCollection = "registrations";

	public static void main(String[] args) {
		new CommandLine(new StudentCoursesSwingApp()).execute(args);
	}

	@Override
	public Void call() throws Exception {
		EventQueue.invokeLater(() -> {
			try {
				MongoClient mongoClient = new MongoClient(new ServerAddress(mongoHost, mongoPort));

				SwingUtilities.invokeLater(() -> {
					RegistrationSwingView registrationView = new RegistrationSwingView();
					RegistrationController controller = new RegistrationController(
							new MongoTransactionManager(mongoClient, databaseName, courseCollection, studentCollection,
									registrationCollection),
							registrationView);
					registrationView.setRegistrationController(controller);
					registrationView.addWindowListener(new WindowAdapter() {
						@Override
						public void windowClosed(WindowEvent event) {
							mongoClient.close();
						}
					});
					registrationView.setVisible(true);
				});
			} catch (Exception e) {
				Logger.getLogger(getClass().getName()).log(Level.SEVERE, "Exception in StudentCoursesApplication", e);
			}
		});

		return null;

	}
}
