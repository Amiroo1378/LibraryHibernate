package com.example.library;

import com.example.library.model.Book;
import com.example.library.util.HibernateUtil;
import org.hibernate.Session;
import org.hibernate.Transaction;

import java.util.List;
import java.util.Scanner;

public class App {

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);

        while(true) {
            System.out.println("\nانتخاب عملیات:");
            System.out.println("1. اضافه کردن کتاب جدید");
            System.out.println("2. نمایش همه کتاب‌ها");
            System.out.println("3. به‌روزرسانی کتاب");
            System.out.println("4. حذف کتاب");
            System.out.println("5. خروج");

            System.out.print("عدد عملیات را وارد کنید: ");
            int choice = scanner.nextInt();
            scanner.nextLine();

            switch (choice) {
                case 1:
                    addBook(scanner);
                    break;
                case 2:
                    listBooks();
                    break;
                case 3:
                    updateBook(scanner);
                    break;
                case 4:
                    deleteBook(scanner);
                    break;
                case 5:
                    HibernateUtil.shutdown();
                    System.out.println("خروج از برنامه...");
                    scanner.close();
                    System.exit(0);
                default:
                    System.out.println("گزینه نامعتبر، دوباره تلاش کنید.");
            }
        }
    }

    private static void addBook(Scanner scanner) {
        System.out.print("نام کتاب: ");
        String bookName = scanner.nextLine();

        System.out.print("نویسنده: ");
        String author = scanner.nextLine();

        System.out.print("سال انتشار: ");
        int year = scanner.nextInt();
        scanner.nextLine();

        Book book = new Book(bookName, author, year);

        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            Transaction tx = session.beginTransaction();
            session.save(book);
            tx.commit();
            System.out.println("کتاب با موفقیت اضافه شد.");
        }
    }

    private static void listBooks() {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            List<Book> books = session.createQuery("from Book", Book.class).list();
            if (books.isEmpty()) {
                System.out.println("کتابی یافت نشد.");
            } else {
                books.forEach(System.out::println);
            }
        }
    }

    private static void updateBook(Scanner scanner) {
        System.out.print("شناسه کتاب برای ویرایش: ");
        int id = scanner.nextInt();
        scanner.nextLine();

        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            Book book = session.get(Book.class, id);
            if (book == null) {
                System.out.println("کتابی با این شناسه یافت نشد.");
                return;
            }

            System.out.print("نام جدید کتاب (" + book.getBookName() + "): ");
            String newName = scanner.nextLine();
            if (!newName.trim().isEmpty()) {
                book.setBookName(newName);
            }

            System.out.print("نویسنده جدید (" + book.getAuthor() + "): ");
            String newAuthor = scanner.nextLine();
            if (!newAuthor.trim().isEmpty()) {
                book.setAuthor(newAuthor);
            }

            System.out.print("سال جدید (" + book.getYear() + "): ");
            String yearStr = scanner.nextLine();
            if (!yearStr.trim().isEmpty()) {
                book.setYear(Integer.parseInt(yearStr));
            }

            Transaction tx = session.beginTransaction();
            session.update(book);
            tx.commit();

            System.out.println("کتاب با موفقیت به‌روزرسانی شد.");
        }
    }

    private static void deleteBook(Scanner scanner) {
        System.out.print("شناسه کتاب برای حذف: ");
        int id = scanner.nextInt();
        scanner.nextLine();

        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            Book book = session.get(Book.class, id);
            if (book == null) {
                System.out.println("کتابی با این شناسه یافت نشد.");
                return;
            }

            Transaction tx = session.beginTransaction();
            session.delete(book);
            tx.commit();

            System.out.println("کتاب با موفقیت حذف شد.");
        }
    }
}
