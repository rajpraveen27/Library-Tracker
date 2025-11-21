import java.io.*;
import java.util.*;

public class Library {
    private HashMap<Integer, Book> books;
    private int bookIdCounter = 1;
    private static final String FILE_NAME = "books.dat";

    public Library() {
        loadBooksFromFile();
    }

    public boolean addBook(String name, String author) {
        books.put(bookIdCounter, new Book(bookIdCounter, name, author));
        bookIdCounter++;
        saveBooksToFile();
        return true;
    }

    public List<Book> getAllBooks() {
        return new ArrayList<>(books.values());
    }

    public boolean borrowBook(int id) {
        if (books.containsKey(id) && !books.get(id).isBorrowed()) {
            books.get(id).setBorrowedStatus(true);
            saveBooksToFile();
            return true;
        }
        return false;
    }

    public boolean returnBook(int id) {
        if (books.containsKey(id) && books.get(id).isBorrowed()) {
            books.get(id).setBorrowedStatus(false);
            saveBooksToFile();
            return true;
        }
        return false;
    }

    private void saveBooksToFile() {
        try (ObjectOutputStream out = new ObjectOutputStream(new FileOutputStream(FILE_NAME))) {
            out.writeObject(books);
            out.writeInt(bookIdCounter);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    @SuppressWarnings("unchecked")
    private void loadBooksFromFile() {
        try (ObjectInputStream in = new ObjectInputStream(new FileInputStream(FILE_NAME))) {
            books = (HashMap<Integer, Book>) in.readObject();
            bookIdCounter = in.readInt();
        } catch (Exception e) {
            books = new HashMap<>();
            bookIdCounter = 1;
        }
    }
}
