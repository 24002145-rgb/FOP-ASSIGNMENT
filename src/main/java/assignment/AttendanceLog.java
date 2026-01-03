package assignment;
import java.io.*;
import java.nio.file.Files;
import java.time.*;
import java.time.format.DateTimeFormatter;
import java.util.*;

public class AttendanceLog {

    static final String EMPLOYEE_FILE = "employee.csv";
    static final String OUTLET_FILE = "outlet.csv";
    static final String ATTENDANCE_FILE = "attendance.csv";

    public static void main(String[] args) throws Exception {
        Scanner sc = new Scanner(System.in);
        System.out.print("1. Clock In");
        System.out.print("\n2. Clock Out");
        System.out.print("\nChoose: ");
        int choice = sc.nextInt();
        sc.nextLine();

        System.out.print("Enter Employee ID: ");
        String ID = sc.nextLine().toUpperCase();

        String[] empData = getEmployee(ID);
        if (empData == null) {
            System.out.println("Employee ID not found");
            return;
        }

        String name = empData[1];
        String outlet = getOutletFromAttendance(ID);

        LocalDate date = LocalDate.now();
        LocalTime time = LocalTime.now();
        DateTimeFormatter format = DateTimeFormatter.ofPattern("HH:mm");

        if (choice == 1) {
            if (alreadyClockin(ID, date)) {
                System.out.println("You already have clock in today.");
                return;
            }
            clockIn(ID, name, outlet, date, time, format);
        } else if (choice == 2) {
            clockOut(ID, time, format);
        } else {
            System.out.println("Invalid.");
        } //to prevent double clock in and clock out
    }

    //clock in
    static void clockIn(String ID, String name, String outlet, LocalDate date, LocalTime time,
                        DateTimeFormatter format) throws Exception{

        try(FileWriter fw = new FileWriter(ATTENDANCE_FILE, true)){
            fw.write(ID + "," + name + "," + outlet + "," + date + "," + time.format(format) + ",-,0\n");
        }
        System.out.println("\nAttendance Log - Clock In");
        System.out.println("Employee ID: " + ID);
        System.out.println("Name       : " + name);
        System.out.println("Outlet     : " + outlet);
        System.out.println("Date       : " + date);
        System.out.println("Time       : " + time.format(format));
    }
    //clock out
    static void clockOut(String ID, LocalTime outTime, DateTimeFormatter format) throws Exception{

        File file = new File(ATTENDANCE_FILE);
        List<String> lines = new ArrayList<>();
        boolean updated = false;

        BufferedReader br = new BufferedReader(new FileReader(file));
        String line;

        while((line = br.readLine()) != null){
            String[] d = line.split(",");

            if(d[0].equals(ID) && d[5].equals("-")){
                LocalTime inTime = LocalTime.parse(d[4], format);
                double hours = Duration.between(inTime, outTime).toMinutes()/60.0;
                hours = Math.round(hours*10.0)/10.0;

                lines.add(d[0] + "," + d[1] + "," + d[2] + "," + d[3] + "," + d[4] +
                        "," + outTime.format(format) + "," + hours);

                System.out.println("\nAttendance Log - Clock Out");
                System.out.println("Employee ID : " + d[0]);
                System.out.println("Name        : " + d[1]);
                System.out.println("Outlet      : " + getOutletFromAttendance(ID));
                System.out.println("Date        : " + d[3]);
                System.out.println("Time        : " + outTime.format(format));
                System.out.println("Total Hours : " + hours + " hours");

                updated = true;
            } else{
                lines.add(line);
            }
        }
        br.close();

        if (!updated){
            System.out.println("No clock in record found");
            return;
        }
        try (FileWriter fw = new FileWriter(file)){
            for (String l : lines){
                fw.write(l + "\n");
            }
        }
    }
    //check active clock in
    static boolean alreadyClockin(String ID, LocalDate today) throws Exception {
        BufferedReader br = new BufferedReader(new FileReader(ATTENDANCE_FILE));
        String line;

        while ((line = br.readLine()) != null) {
            String[] d = line.split(",");

            if (d[0].equals(ID) &&
                    d[3].equals(today.toString()) &&
                    d[5].equals("-")) {

                br.close();
                return true;
            }
        }
        br.close();
        return false;
    }

    static String[] getEmployee(String id) throws Exception {
        BufferedReader br = new BufferedReader(new FileReader(EMPLOYEE_FILE));
        String line;
        while ((line = br.readLine()) != null) {
            String[] d = line.split(",");
            if (d[0].equals(id)) {
                br.close();
                return d;
            }
        }
        br.close();
        return null;
    }

    static String getOutletFromAttendance(String id) throws Exception {
        BufferedReader br = new BufferedReader(new FileReader(ATTENDANCE_FILE));
        String line;
        String outlet = "Unknown Outlet";

        while ((line = br.readLine()) != null) {
            String[] d = line.split(",");
            if (d[0].equalsIgnoreCase(id)) {
                outlet = d[2]; // keep updating → last record wins
            }
        }
        br.close();
        return outlet;
    }
}
