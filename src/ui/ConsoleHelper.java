package ui;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.Scanner;

public class ConsoleHelper {
    private static final Scanner SCANNER = new Scanner(System.in);
    private static final DateTimeFormatter DATE_FMT = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    // Nhap chuoi bat buoc (khong duoc rong)
    public static String readNonEmptyString(String prompt) {
        while (true) {
            System.out.print(prompt);
            String val = SCANNER.nextLine().trim();
            if (!val.isEmpty()) {
                return val;
            }
            System.out.println("Khong duoc bo trong! Vui long nhap lai.");
        }
    }

    // Nhap chuoi cho phep rong (dung cho bo loc)
    public static String readOptionalString(String prompt) {
        System.out.print(prompt);
        return SCANNER.nextLine().trim();
    }

    // Nhap ma dinh danh (khong rong, khong chua khoang trang, chi chu/so/gach ngang/gach duoi)
    public static String readCode(String prompt) {
        while (true) {
            String code = readNonEmptyString(prompt);
            if (code.matches("[A-Za-z0-9_-]+")) {
                return code;
            }
            System.out.println("Ma chi duoc chua chu cai, so, '-' hoac '_' (khong dau, khong khoang trang)!");
        }
    }

    // Nhap ten nguoi / ten san pham / thuong hieu (khong rong, co it nhat 1 ky tu chu hoac so)
    public static String readTextLabel(String prompt, int minLen, int maxLen) {
        while (true) {
            String text = readNonEmptyString(prompt);
            if (text.length() < minLen || text.length() > maxLen) {
                System.out.printf("Do dai phai tu %d den %d ky tu!%n", minLen, maxLen);
                continue;
            }
            if (!text.matches(".*[A-Za-z0-9].*")) {
                System.out.println("Chuoi phai chua ky tu chu hoac so hop le!");
                continue;
            }
            return text;
        }
    }

    // Nhap mat khau (khong rong, toi thieu 4 ky tu, khong khoang trang)
    public static String readPassword(String prompt) {
        while (true) {
            String pass = readNonEmptyString(prompt);
            if (pass.contains(" ")) {
                System.out.println("Mat khau khong duoc chua khoang trang!");
                continue;
            }
            if (pass.length() < 4) {
                System.out.println("Mat khau phai co it nhat 4 ky tu!");
                continue;
            }
            return pass;
        }
    }

    // Nhap so nguyen trong khoang [min, max]
    public static int readIntInRange(String prompt, int min, int max) {
        while (true) {
            System.out.print(prompt);
            String raw = SCANNER.nextLine().trim();
            if (raw.isEmpty()) {
                System.out.println("Khong duoc bo trong! Vui long nhap so nguyen.");
                continue;
            }
            try {
                int val = Integer.parseInt(raw);
                if (val < min || val > max) {
                    System.out.printf("Gia tri phai nam trong khoang [%d .. %d]!%n", min, max);
                    continue;
                }
                return val;
            } catch (NumberFormatException e) {
                System.out.println("Vui long nhap dung dinh dang so nguyen!");
            }
        }
    }

    // Nhap so luong duong (lon hon 0)
    public static int readPositiveQuantity(String prompt) {
        return readIntInRange(prompt, 1, 1000000);
    }

    // Nhap size giay dep hop le (20 .. 55)
    public static int readShoeSize(String prompt) {
        return readIntInRange(prompt, 20, 55);
    }

    // Nhap gia tien duong (> 0 va khong qua lon)
    public static double readPrice(String prompt) {
        while (true) {
            System.out.print(prompt);
            String raw = SCANNER.nextLine().trim();
            if (raw.isEmpty()) {
                System.out.println("Gia tien khong duoc bo trong!");
                continue;
            }
            try {
                double val = Double.parseDouble(raw);
                if (Double.isNaN(val) || Double.isInfinite(val) || val <= 0) {
                    System.out.println("Gia tien phai lon hon 0!");
                    continue;
                }
                if (val > 1_000_000_000) {
                    System.out.println("Gia tien vuot qua muc cho phep (<= 1,000,000,000 VND)!");
                    continue;
                }
                return val;
            } catch (NumberFormatException e) {
                System.out.println("Gia tien phai la so hop le (VD: 1500000)!");
            }
        }
    }

    // Nhap moc gia loc (>= 0)
    public static double readFilterPrice(String prompt) {
        while (true) {
            System.out.print(prompt);
            String raw = SCANNER.nextLine().trim();
            if (raw.isEmpty()) {
                System.out.println("Moc gia khong duoc bo trong!");
                continue;
            }
            try {
                double val = Double.parseDouble(raw);
                if (Double.isNaN(val) || Double.isInfinite(val) || val < 0) {
                    System.out.println("Moc gia phai lon hon hoac bang 0!");
                    continue;
                }
                return val;
            } catch (NumberFormatException e) {
                System.out.println("Vui long nhap so hop le!");
            }
        }
    }

    // Nhap ngay dd/MM/yyyy khong bo trong
    public static LocalDate readDate(String prompt) {
        while (true) {
            String raw = readNonEmptyString(prompt);
            try {
                return LocalDate.parse(raw, DATE_FMT);
            } catch (DateTimeParseException e) {
                System.out.println("Sai dinh dang ngay! Vui long nhap dung dd/MM/yyyy (VD: 01/12/2026).");
            }
        }
    }
}