//readers
import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.Month;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.util.Scanner;

//class
public class MotorPH {

        // general scanner
        static Scanner sc = new Scanner(System.in);


        /* =====================================================
                TOTAL WORKED HOURS COMPUTATION (method 1)
        ===================================================== */

        private static double computeCutoffHours( String employeeNo, LocalDate start, LocalDate end) {

                double totalHours = 0;

                // formatter
                DateTimeFormatter formatter = DateTimeFormatter.ofPattern("H:mm");
                DateTimeFormatter dateFormatter = DateTimeFormatter.ofPattern("M/d/yyyy");

                // reader
                try (BufferedReader br = new BufferedReader(new FileReader("src/attendance.csv"))) {

                br.readLine();
                String line;

                // conditions
                while ((line = br.readLine()) != null) {

                        String[] data = line.split(",");

                        if (!data[0].equals(employeeNo))
                                continue;

                        LocalDate date = LocalDate.parse(data[3].trim(), dateFormatter);

                        // cutoff filter
                        if (date.isBefore(start) || date.isAfter(end))
                                continue;

                        LocalTime in = LocalTime.parse(data[4].trim(), formatter);
                        LocalTime out = LocalTime.parse(data[5].trim(), formatter);

                        // payroll rules
                        LocalTime workStart = LocalTime.of(8, 0);
                        LocalTime graceEnd  = LocalTime.of(8, 10);
                        LocalTime workEnd   = LocalTime.of(17, 0);

                        // apply grace period
                        if (!in.isAfter(graceEnd)) {
                                in = workStart;
                        }

                        // no overtime allowed
                        if (out.isAfter(workEnd)) {
                                out = workEnd;
                        }

                        // if employee logs in after 5PM, skip!
                        if (in.isAfter(workEnd))
                                continue;

                        Duration d = Duration.between(in, out);
                        long minutes = d.toMinutes();

                        if (minutes <= 0)
                                continue;

                        // deduct 1 hour break
                       if (minutes > 60) {
                                minutes -= 60;
                                } else {
                                minutes = 0;
                        }

                        totalHours += minutes / 60.0;
                }

                } catch (Exception e) { // pansalo para hindi mag crash
                        e.printStackTrace();
                }
                return totalHours;
        }


        /* =====================================================
                        Cutoff Date (method 2)
        ===================================================== */

        public static LocalDate[] getCutoffDates(int year, int month) {

                LocalDate firstStart = LocalDate.of(year, month, 1);
                LocalDate firstEnd = LocalDate.of(year, month, 15);

                LocalDate secondStart = LocalDate.of(year, month, 16);
                LocalDate secondEnd = LocalDate.of(year, month,
                        YearMonth.of(year, month).lengthOfMonth());

                return new LocalDate[] { firstStart, firstEnd, secondStart, secondEnd };
        }


        /* =====================================================
                Gross Salary Computations (method 3)
        ===================================================== */

        public static double computeGross(double hours, double rate) {
                return hours * rate;
        }


         /* =====================================================
                        SSS computation (method 4)
        ===================================================== */
 
        public static double computeSSS(double monthlyGross) {

                String file = "src/sss.csv";
                double lastEmployeeShare = 0;

                try (BufferedReader br = new BufferedReader(new FileReader(file))) {

                        br.readLine(); // skip header
                        String line;

                        while ((line = br.readLine()) != null) {

                                if (line.trim().isEmpty()) continue;

                                String[] data = line.split(",");

                                double rangeFrom = Double.parseDouble(data[0].trim());
                                String rangeToText = data[1].trim();
                                double employeeShare = Double.parseDouble(data[3].trim());

                                lastEmployeeShare = employeeShare;

                                if (rangeToText.equalsIgnoreCase("Over")) {
                                        if (monthlyGross >= rangeFrom) {
                                        return employeeShare;
                                        }
                                } else {
                                        double rangeTo = Double.parseDouble(rangeToText);

                                        if (monthlyGross >= rangeFrom && monthlyGross <= rangeTo) {
                                        return employeeShare;
                                        }
                                }
                        }

                } catch (Exception e) {
                        e.printStackTrace();
                }

                return lastEmployeeShare;
        }


        /* =====================================================
                        Pag-ibig computation (method 5)
        ===================================================== */

        public static double computePagibig(double monthlyGross) {

                String file = "src/pagibig.csv";
                double contribution = 0;

                try (BufferedReader br = new BufferedReader(new FileReader(file))) {

                        br.readLine(); // skip header
                        String line;

                        while ((line = br.readLine()) != null) {

                        if (line.trim().isEmpty()) continue;

                        String[] data = line.split(",");

                        double rangeFrom = Double.parseDouble(data[0].trim());
                        double rangeTo = Double.parseDouble(data[1].trim());
                        double rate = Double.parseDouble(data[2].trim());

                        if (monthlyGross >= rangeFrom && monthlyGross <= rangeTo) {
                                contribution = monthlyGross * rate;
                                break;
                        }
                        }

                } catch (Exception e) {
                                e.printStackTrace();
                }

                return Math.min(contribution, 100); 
        }


        /* =====================================================
                        Philhealth computation (method 6)
        ===================================================== */

        public static double computePhilhealth(double monthlyGross) {

        String file = "src/philhealth.csv";
        double employeeShare = 0;

        try (BufferedReader br = new BufferedReader(new FileReader(file))) {

                br.readLine(); // skip header
                String line;

                while ((line = br.readLine()) != null) {

                if (line.trim().isEmpty()) continue;

                String[] data = line.split(",");

                double rangeFrom = Double.parseDouble(data[0].trim());
                String rangeToText = data[1].trim();
                double rate = Double.parseDouble(data[2].trim());

                double computedSalary = monthlyGross;

                if (rangeToText.equalsIgnoreCase("Over")) {

                        if (monthlyGross >= rangeFrom) {
                        computedSalary = monthlyGross;
                        }

                        } else {

                        double rangeTo = Double.parseDouble(rangeToText);

                        if (monthlyGross >= rangeFrom && monthlyGross <= rangeTo) {
                        computedSalary = monthlyGross;
                        }

                        
                        if (monthlyGross > rangeTo) {
                        computedSalary = rangeTo;
                        }

                        
                        if (monthlyGross < rangeFrom) {
                        computedSalary = rangeFrom;
                        }
                        }

                        double totalPremium = computedSalary * rate;
                        employeeShare = totalPremium / 2; // devided to 2% for employee share
                        break;
                        }
                        

                } catch (Exception e) {
                        e.printStackTrace();
                }

                return employeeShare;
        }


        /* =====================================================
                Withholding Tax computation (method 7)
        ===================================================== */
        
        public static double withholdingTax(double taxableIncome) {

                String file = "src/withholding.csv";

                try (BufferedReader br = new BufferedReader(new FileReader(file))) {

                        br.readLine(); // skip header
                        String line;

                        while ((line = br.readLine()) != null) {

                        if (line.trim().isEmpty()) continue;

                        String[] data = line.split(",");

                        double over = Double.parseDouble(data[1].trim());
                        String notOverText = data[2].trim();
                        double baseTax = Double.parseDouble(data[3].trim());
                        double rate = Double.parseDouble(data[4].trim());

                        if (notOverText.equalsIgnoreCase("Over")) {

                                if (taxableIncome >= over) {
                                return baseTax + (taxableIncome - over) * rate;
                                }

                        } else {

                                double notOver = Double.parseDouble(notOverText);

                                if (taxableIncome >= over && taxableIncome <= notOver) {
                                return baseTax + (taxableIncome - over) * rate;
                                }
                        }
                        }

                } catch (Exception e) {
                        e.printStackTrace();
                }

                return 0;
        }
        


// < ----------------- MAIN ------------------------------ MAIN ------------------------ MAIN ----------------------->

        public static void main(String[] args) {


            // __________________LOGIN SYSTEM________________________
        

            // enter username
            System.out.print("Enter username: ");
            String username = sc.nextLine();

            // condition
                if (!username.equals("payroll_staff") && !username.equals("employee")) {
                        System.out.println("\n");
                        System.out.println("Incorrect username!");
                        System.out.println("\n");
                        System.out.println("Program terminated.");
                        System.out.println("\n");
                        return;
                }

            // enter password
            System.out.print("Enter password: ");
            String password = sc.nextLine();

                // condition
                if (username.equals("payroll_staff") && password.equals("12345")) {
                        payrollMenu();

                        } else if (username.equals("employee") && password.equals("12345")) {
                                employeeMenu();

                        } else {
                                System.out.println("\n");
                                System.out.println("Incorrect password!");
                                System.out.println("\n");
                                System.out.println("Program terminated.");
                                System.out.println("\n");
                }
        }

        /* =====================================================
                        Compute Deductions (method 1)
        ===================================================== */

        public static double[] computeDeductions(double monthlyGross) {

                double sss = computeSSS(monthlyGross);
                double philhealth = computePhilhealth(monthlyGross);
                double pagibig = computePagibig(monthlyGross);

                double totalGovernment = sss + philhealth + pagibig;
                double taxableIncome = monthlyGross - totalGovernment;
                double tax = withholdingTax(taxableIncome);

                double totalDeduction = totalGovernment + tax;

                return new double[] { sss, philhealth, pagibig, tax, totalDeduction };
        }


        /* =====================================================
                        Employee Menu (method 2)
        ===================================================== */

        public static void employeeMenu() {

                System.out.println("\n1. View Employee Details");
                System.out.println("2. Exit");
                System.out.print("Choose option (1 or 2): ");

                int choice = sc.nextInt();
                sc.nextLine();

                if (choice == 1) {
                        forEmployee();

                        } else if (choice == 2) {

                        System.out.println("\n");
                        System.out.println("\nThank You for using MotorPH Payroll System!");
                        System.out.println("\n");
                }
        }


        /* =====================================================
                        Employee View Details (method 3)
        ===================================================== */

        public static void forEmployee() {

                System.out.print("Enter your employee number: ");
                String number = sc.nextLine();
                System.out.println();

                boolean found = false;

                String fileforemployee = "src/details.csv";

                try (BufferedReader br = new BufferedReader(new FileReader(fileforemployee))) {

                        br.readLine(); // skip header
                        String line;

                        while ((line = br.readLine()) != null) {

                                if (line.trim().isEmpty()) continue;

                                String[] data = line.split(",(?=(?:[^\"]*\"[^\"]*\")*[^\"]*$)");

                                String employeeNo = data[0].trim();


                                if (employeeNo.equals(number)) {

                                        found = true;

                                        String fullName = data[1] + ", " + data[2];
                                        String birthday = data[3];

                                        // employee details
                                        System.out.println("===================================================================");
                                        System.out.printf("%40s%n", "Employee Details");
                                        System.out.println("===================================================================");

                                        System.out.println("Employee No.: " + employeeNo);
                                        System.out.println("Employee Name: " + fullName);
                                        System.out.println("Employee Birthday: " + birthday);
                                        System.out.println("___________________________________________________________________");

                                        break;
                                }
                        }

                        } catch (IOException e) {
                                e.printStackTrace();
                        }

                        if (!found) {
                                System.out.println("\n");
                                System.out.println("Employee number does not exist.");
                                System.out.println("\n");
                }
        }


        /* =====================================================
                        Payroll Menu (method 4)
        ===================================================== */

        public static void payrollMenu() {

                System.out.println("\n1. Process Payroll");
                System.out.println("2. Exit the program");
                System.out.print("Choose option: ");

                int choice = sc.nextInt();
                sc.nextLine();

                if (choice == 1) {

                        System.out.println("\n1. One employee");
                        System.out.println("2. All employees");
                        System.out.println("3. Exit the program");
                        System.out.print("Choose option: ");

                        int option = sc.nextInt();
                        sc.nextLine();

                        if (option == 1) {

                        processOneEmployee();

                        } else if (option == 2) {

                        processAllPayroll();
                         

                        } else if (option == 3) {
                                System.out.println("\n");
                                System.out.println("Thank You for using MotorPH Payroll System!"); 
                                System.out.println("\n");
                        }
                }

                if (choice == 2) {
                        System.out.println("\n");
                        System.out.println("Thank You for using MotorPH Payroll System!");
                        System.out.println("\n");
                }
        }
    


         /* =====================================================
                      Process  One Employee (method 5)
        ===================================================== */

        public static void processOneEmployee() {

                System.out.print("Enter an employee number: ");
                String number = sc.nextLine();
                System.out.println();

                boolean found = false;
                String file = "src/details.csv";

                try (BufferedReader br = new BufferedReader(new FileReader(file))) {

                        br.readLine();
                        String line;

                        while ((line = br.readLine()) != null) {

                                if (line.trim().isEmpty()) continue;

                                String[] data = line.split(",(?=(?:[^\"]*\"[^\"]*\")*[^\"]*$)");
                                String employeeNo = data[0].trim();

                               if (!employeeNo.equals(number)) {
                                        continue;
                                }
                                        found = true;                            

                                String fullName = data[1] + ", " + data[2];
                                String birthday = data[3];
                                double hourlyRate = Double.parseDouble(data[18].trim());


                                // employee details
                                System.out.println("\n===================================");
                                System.out.println("Employee # : " + employeeNo);
                                System.out.println("Employee Name : " + fullName);
                                System.out.println("Birthday : " + birthday);
                                System.out.println("=====================================");
                                


                                // loop
                                for (int month = 6; month <= 12; month++) {

                                        int year = 2024;
                                        
                                        LocalDate[] cutoffs = getCutoffDates(year, month);
                                        LocalDate firstStart = cutoffs[0];
                                        LocalDate firstEnd = cutoffs[1];
                                        LocalDate secondStart = cutoffs[2];
                                        LocalDate secondEnd = cutoffs[3];
                                        double firstHours = computeCutoffHours (employeeNo, firstStart, firstEnd);
                                        double firstGross = computeGross(firstHours, hourlyRate);
                                        double firstNet = firstGross;
                                        double secondHours = computeCutoffHours(employeeNo, secondStart, secondEnd);
                                        double secondGross = computeGross(secondHours, hourlyRate);
                                        double totalGross = firstGross + secondGross;
                                        double[] deductions = computeDeductions(totalGross);
                                        double sss = deductions[0];
                                        double philhealth = deductions[1];
                                        double pagibig = deductions[2];
                                        double tax = deductions[3];
                                        double totalDeduction = deductions[4];
                                        double secondNet = secondGross - totalDeduction;

                                        

                                        // first cutoff  
                                        System.out.println("\nCutoff Date: " + Month.of(month) + " 1 to 15");
                                        System.out.println("-----------------------------------");
                                        System.out.println("Total Hours Worked : " + firstHours);
                                        System.out.println("Gross Salary: " + firstGross);
                                        System.out.println("Net Salary: " + firstNet);


                                        // second cutoff 
                                        System.out.println("\nCutoff Date: " + Month.of(month) + " 16 to "+ secondEnd.getDayOfMonth());
                                        System.out.println("-----------------------------------");
                                        System.out.println("Total Hours Worked : " + secondHours);
                                        System.out.println("Gross Salary: " + secondGross);
                                        System.out.println("Deductions:");
                                        System.out.println("    SSS: " + sss);
                                        System.out.println("    PhilHealth: " + philhealth);
                                        System.out.println("    Pag-IBIG: " + pagibig);
                                        System.out.println("    Tax: " + tax);
                                        System.out.println("Net Salary: " + secondNet);

                                        System.out.print("-----------------------------------");
                                        System.out.println("\n");
                                }

                                        System.out.println("-----------------------------------");
                                        break;
                        }

                        } catch (Exception e) {  //pansalo para hindi mag crash
                                e.printStackTrace(); 
                        }

                        if (!found) {
                                System.out.println("\n");
                                System.out.println("Employee number does not exist.");
                                System.out.println("\n");
                        }
                }
        


         /* =====================================================
                      Process  All Employee (method 5)
        ===================================================== */

        public static void processAllPayroll() {

                String atData = "src/details.csv";

                try (BufferedReader br = new BufferedReader(new FileReader(atData))) {

                        br.readLine();
                        String line;


                        
                        while ((line = br.readLine()) != null) {

                                if (line.trim().isEmpty()) continue;

                                String[] data = line.split(",(?=(?:[^\"]*\"[^\"]*\")*[^\"]*$)");

                                String employeeNo = data[0];
                                String fullName = data[1] + ", " + data[2];
                                String birthday = data[3];
                                double hourlyRate = Double.parseDouble(data[18].trim());


                                // employee details
                                System.out.println("\n===================================");
                                System.out.println("Employee # : " + employeeNo);
                                System.out.println("Employee Name : " + fullName);
                                System.out.println("Birthday : " + birthday);
                                System.out.println("===================================");
                                System.out.println("\n");


                                // loop
                                for (int month = 6; month <= 12; month++) {

                                        int year = 2024;

                                        LocalDate[] cutoffs = getCutoffDates(year, month);
                                        LocalDate firstStart = cutoffs[0];
                                        LocalDate firstEnd = cutoffs[1];
                                        LocalDate secondStart = cutoffs[2];
                                        LocalDate secondEnd = cutoffs[3];
                                        double firstCutoff = computeCutoffHours(employeeNo, firstStart, firstEnd);
                                        double firstGross = computeGross(firstCutoff, hourlyRate);
                                        double firstNet = firstGross;
                                        double secondCutoff = computeCutoffHours(employeeNo, secondStart, secondEnd);
                                        double secondGross = computeGross(secondCutoff, hourlyRate);
                                        double monthlyGross = firstGross + secondGross;
                                        double[] deductions = computeDeductions(monthlyGross);
                                        double sss = deductions[0];
                                        double philhealth = deductions[1];
                                        double pagibig = deductions[2];
                                        double tax = deductions[3];
                                        double totalDeduction = deductions[4];
                                        double secondNet = secondGross - totalDeduction;


                                        // first cutoff 
                                        System.out.println("\nCutoff Date: " + Month.of(month) + " 1 to 15");
                                        System.out.println("-----------------------------------");
                                        System.out.println("Total Hours Worked : " + firstCutoff);
                                        System.out.println( "Gross Salary: " + firstGross);
                                        System.out.println( "Net Salary: " + firstNet);


                                        // second cutoff
                                        System.out.println("\nCutoff Date: " + Month.of(month) + " 16 to " + secondEnd.getDayOfMonth());
                                        System.out.println("-----------------------------------");
                                        System.out.println("Total Hours Worked : " + secondCutoff);
                                        System.out.println( "Gross Salary: " + secondGross);
                                        System.out.println("Deductions:");
                                        System.out.println("    SSS: " + sss);
                                        System.out.println("    PhilHealth: " + philhealth);
                                        System.out.println("    Pag-IBIG: " + pagibig);
                                        System.out.println("    Tax: " + tax);
                                        System.out.println( "Net Salary: " + secondNet);

                                        System.out.println("-----------------------------------");
                                        System.out.println("\n");
                                }

                                        System.out.println("-----------------------------------");
                        }

                        } catch (Exception e) {  //pansalo para hindi mag crash
                                e.printStackTrace();
                }
        }
}


