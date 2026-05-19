import java.util.Scanner;

public class StudentManagementSystem {
    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        StudentDAO studentDAO = new StudentDAO();
        AdminDAO adminDAO = new AdminDAO();

        System.out.println("===== Admin Login =====");

        System.out.print("Enter Username: ");
        String username = sc.nextLine();

        System.out.print("Enter Password: ");
        String password = sc.nextLine();

        if (!adminDAO.login(username, password)) {
            System.out.println("Invalid username or password. Access denied.");
            sc.close();
            return;
        }

        System.out.println("Login successful. Welcome, " + username + "!");

        int choice;

        do {
            System.out.println("\n===== Student Record Management System =====");
            System.out.println("1. Add Student");
            System.out.println("2. Display All Students");
            System.out.println("3. Search Student");
            System.out.println("4. Update Student");
            System.out.println("5. Delete Student");
            System.out.println("6. Exit");
            System.out.print("Enter your choice: ");

            choice = sc.nextInt();

            switch (choice) {
                case 1:
                    System.out.print("Enter Roll No: ");
                    int rollNo = sc.nextInt();
                    sc.nextLine();

                    System.out.print("Enter Name: ");
                    String name = sc.nextLine();

                    System.out.print("Enter Course: ");
                    String course = sc.nextLine();

                    System.out.print("Enter Marks: ");
                    double marks = sc.nextDouble();

                    Student student = new Student(rollNo, name, course, marks);
                    studentDAO.addStudent(student);
                    break;

                case 2:
                    studentDAO.displayAllStudents();
                    break;

                case 3:
                    System.out.print("Enter Roll No to search: ");
                    int searchRollNo = sc.nextInt();
                    studentDAO.searchStudent(searchRollNo);
                    break;

                case 4:
                    System.out.print("Enter Roll No to update: ");
                    int updateRollNo = sc.nextInt();
                    sc.nextLine();

                    System.out.print("Enter New Name: ");
                    String newName = sc.nextLine();

                    System.out.print("Enter New Course: ");
                    String newCourse = sc.nextLine();

                    System.out.print("Enter New Marks: ");
                    double newMarks = sc.nextDouble();

                    Student updatedStudent = new Student(updateRollNo, newName, newCourse, newMarks);
                    studentDAO.updateStudent(updatedStudent);
                    break;

                case 5:
                    System.out.print("Enter Roll No to delete: ");
                    int deleteRollNo = sc.nextInt();
                    studentDAO.deleteStudent(deleteRollNo);
                    break;

                case 6:
                    System.out.println("Exiting application. Thank you.");
                    break;

                default:
                    System.out.println("Invalid choice. Please try again.");
            }

        } while (choice != 6);

        sc.close();
    }
}