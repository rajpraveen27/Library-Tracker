import java.io.Serializable;

public class Book implements Serializable {
    private final int id;
    private String name;
    private String author;
    private boolean isBorrowed;

    public Book(int id, String name, String author) {
        this.id = id;
        this.name = name;
        this.author = author;
        this.isBorrowed = false;
    }

    public int getId() {
        return id;
    }

    public String getBookName() {
        return name;
    }

    public String getAuthorName() {
        return author;
    }

    public boolean isBorrowed() {
        return isBorrowed;
    }

    public void setBorrowedStatus(boolean status) {
        this.isBorrowed = status;
    }

    @Override
    public String toString() {
        return id + ". " + name + " by " + author + (isBorrowed ? " [Borrowed]" : " [Available]");
    }
}
