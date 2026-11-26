package com.umair.app.student_courses.view.swing;

import java.awt.Color;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.util.List;

import javax.swing.DefaultListModel;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.WindowConstants;
import javax.swing.border.EmptyBorder;

import com.umair.app.student_courses.controller.RegistrationController;
import com.umair.app.student_courses.model.Registration;
import com.umair.app.student_courses.view.RegistrationView;

public class RegistrationSwingView extends JFrame implements RegistrationView {

	private static final long serialVersionUID = 1L;
	private static final Color ERROR_COLOR = new Color(176, 0, 32);
	private static final Color SUCCESS_COLOR = new Color(0, 112, 74);

	private JPanel contentPane;
	private JTextField txtStudentId;
	private JTextField txtCourseId;
	private JPanel panel;
	private JButton btnRegister;
	private JButton btnShowRegistrations;
	private JLabel lblRegistrations;
	private JScrollPane scrollPane;
	private JList<String> listRegistrations;
	private DefaultListModel<String> listRegistrationModel;
	private JLabel lblStatus;

	private transient RegistrationController registrationController;

	public RegistrationSwingView() {
		setTitle("Student Course Registration");
		buildRegistrationPanel();
	}

	public void setRegistrationController(RegistrationController registrationController) {
		this.registrationController = registrationController;
	}

	@Override
	public void registrationSucceeded(Registration registration) {
		setStatus("Registration successful", SUCCESS_COLOR);
	}

	@Override
	public void registrationFailed(String message) {
		setStatus(message, ERROR_COLOR);
	}

	@Override
	public void showRegistrations(List<Registration> registrations) {
		listRegistrationModel.clear();
		for (Registration registration : registrations) {
			listRegistrationModel
					.addElement(registration.getStudent().getName() + " - " + registration.getCourse().getName());
		}
		clearStatus();
	}

	private void buildRegistrationPanel() {
		setDefaultCloseOperation(WindowConstants.DISPOSE_ON_CLOSE);
		setBounds(100, 100, 535, 358);
		contentPane = new JPanel();
		contentPane.setBorder(new EmptyBorder(20, 10, 10, 10));
		setContentPane(contentPane);
		GridBagLayout gbl_contentPane = new GridBagLayout();
		gbl_contentPane.columnWidths = new int[] { 83, 0, 0 };
		gbl_contentPane.rowHeights = new int[] { 0, 0, 0, 0, 0, 0, 0 };
		gbl_contentPane.columnWeights = new double[] { 0.0, 1.0, Double.MIN_VALUE };
		gbl_contentPane.rowWeights = new double[] { 0.0, 0.0, 0.0, 0.0, 1.0, 0.0, Double.MIN_VALUE };
		contentPane.setLayout(gbl_contentPane);

		JLabel lblStudentId = new JLabel("Student ID");
		GridBagConstraints gbc_lblStudentId = new GridBagConstraints();
		gbc_lblStudentId.fill = GridBagConstraints.HORIZONTAL;
		gbc_lblStudentId.insets = new Insets(0, 0, 5, 5);
		gbc_lblStudentId.gridx = 0;
		gbc_lblStudentId.gridy = 0;
		contentPane.add(lblStudentId, gbc_lblStudentId);

		txtStudentId = new JTextField();
		txtStudentId.addKeyListener(new KeyAdapter() {
			@Override
			public void keyReleased(KeyEvent arg0) {
				updateButtonStates();
			}
		});
		txtStudentId.setName("studentIdField");
		GridBagConstraints gbc_txtStudentId = new GridBagConstraints();
		gbc_txtStudentId.insets = new Insets(0, 0, 5, 0);
		gbc_txtStudentId.fill = GridBagConstraints.HORIZONTAL;
		gbc_txtStudentId.gridx = 1;
		gbc_txtStudentId.gridy = 0;
		contentPane.add(txtStudentId, gbc_txtStudentId);
		txtStudentId.setColumns(10);

		JLabel lblCourseId = new JLabel("Course ID");
		GridBagConstraints gbc_lblCourseId = new GridBagConstraints();
		gbc_lblCourseId.fill = GridBagConstraints.HORIZONTAL;
		gbc_lblCourseId.insets = new Insets(0, 0, 5, 5);
		gbc_lblCourseId.gridx = 0;
		gbc_lblCourseId.gridy = 1;
		contentPane.add(lblCourseId, gbc_lblCourseId);

		txtCourseId = new JTextField();
		txtCourseId.addKeyListener(new KeyAdapter() {
			@Override
			public void keyReleased(KeyEvent arg0) {
				updateButtonStates();
			}
		});
		txtCourseId.setName("courseIdField");
		GridBagConstraints gbc_txtCourseId = new GridBagConstraints();
		gbc_txtCourseId.insets = new Insets(0, 0, 5, 0);
		gbc_txtCourseId.fill = GridBagConstraints.HORIZONTAL;
		gbc_txtCourseId.gridx = 1;
		gbc_txtCourseId.gridy = 1;
		contentPane.add(txtCourseId, gbc_txtCourseId);
		txtCourseId.setColumns(10);

		panel = new JPanel();
		GridBagConstraints gbc_panel = new GridBagConstraints();
		gbc_panel.insets = new Insets(0, 0, 5, 0);
		gbc_panel.gridx = 1;
		gbc_panel.gridy = 2;
		contentPane.add(panel, gbc_panel);
		GridBagLayout gbl_panel = new GridBagLayout();
		gbl_panel.columnWidths = new int[] { 150, 150, 0 };
		gbl_panel.rowHeights = new int[] { 27, 0 };
		gbl_panel.columnWeights = new double[] { 0.0, 0.0, Double.MIN_VALUE };
		gbl_panel.rowWeights = new double[] { 0.0, Double.MIN_VALUE };
		panel.setLayout(gbl_panel);

		btnRegister = new JButton("Register");
		btnRegister.addActionListener(arg0 -> {
			clearStatus();
			registrationController.register(txtStudentId.getText().trim(), txtCourseId.getText().trim());
		});
		btnRegister.setName("registerButton");
		btnRegister.setEnabled(false);
		GridBagConstraints gbc_btnRegister = new GridBagConstraints();
		gbc_btnRegister.fill = GridBagConstraints.BOTH;
		gbc_btnRegister.insets = new Insets(0, 0, 0, 5);
		gbc_btnRegister.gridx = 0;
		gbc_btnRegister.gridy = 0;
		panel.add(btnRegister, gbc_btnRegister);

		btnShowRegistrations = new JButton("Show Registrations");
		btnShowRegistrations.addActionListener(arg0 -> {
			clearStatus();
			registrationController.findRegistrationsForStudent(txtStudentId.getText().trim());
		});
		btnShowRegistrations.setName("showRegistrationsButton");
		btnShowRegistrations.setEnabled(false);
		GridBagConstraints gbc_btnShowRegistrations = new GridBagConstraints();
		gbc_btnShowRegistrations.fill = GridBagConstraints.BOTH;
		gbc_btnShowRegistrations.gridx = 1;
		gbc_btnShowRegistrations.gridy = 0;
		panel.add(btnShowRegistrations, gbc_btnShowRegistrations);

		lblRegistrations = new JLabel("Registrations");
		GridBagConstraints gbc_lblRegistrations = new GridBagConstraints();
		gbc_lblRegistrations.fill = GridBagConstraints.HORIZONTAL;
		gbc_lblRegistrations.insets = new Insets(0, 0, 5, 5);
		gbc_lblRegistrations.gridx = 0;
		gbc_lblRegistrations.gridy = 3;
		contentPane.add(lblRegistrations, gbc_lblRegistrations);

		scrollPane = new JScrollPane();
		GridBagConstraints gbc_scrollPane = new GridBagConstraints();
		gbc_scrollPane.fill = GridBagConstraints.BOTH;
		gbc_scrollPane.gridwidth = 2;
		gbc_scrollPane.insets = new Insets(0, 0, 5, 0);
		gbc_scrollPane.gridx = 0;
		gbc_scrollPane.gridy = 4;
		contentPane.add(scrollPane, gbc_scrollPane);

		listRegistrationModel = new DefaultListModel<>();
		listRegistrations = new JList<>(listRegistrationModel);
		listRegistrations.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
		listRegistrations.setName("registrationsList");
		scrollPane.setViewportView(listRegistrations);

		lblStatus = new JLabel(" ");
		lblStatus.setForeground(ERROR_COLOR);
		lblStatus.setName("statusLabel");
		GridBagConstraints gbc_lblStatus = new GridBagConstraints();
		gbc_lblStatus.gridwidth = 2;
		gbc_lblStatus.gridx = 0;
		gbc_lblStatus.gridy = 5;
		contentPane.add(lblStatus, gbc_lblStatus);
	}

	private void updateButtonStates() {
		boolean hasStudentId = !txtStudentId.getText().trim().isEmpty();
		btnRegister.setEnabled(hasStudentId && !txtCourseId.getText().trim().isEmpty());
		btnShowRegistrations.setEnabled(hasStudentId);
	}

	private void clearStatus() {
		setStatus(" ", ERROR_COLOR);
	}

	private void setStatus(String message, Color color) {
		lblStatus.setText(message);
		lblStatus.setForeground(color);
	}

}
