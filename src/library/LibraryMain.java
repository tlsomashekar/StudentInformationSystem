package library;

public class LibraryMain {
    public static void main(String[] args) {
        System.out.println("LibraryMain starting demo...");
        //creating library manager by loading users and books from files
        LibraryManager lm = new LibraryManager("books.txt", "users.txt");
        try {
            //adding users
            lm.addUser(new User("U1", "Alice"));
            lm.addUser(new User("U2", "Bob"));

            //adding hardCopy books
            lm.addBook(new HardCopyBook("B1", "The Odyssey", "Homer", 1));

            //adding eBooks(digital books meaning they can be borrowed by multiple users simultaneously)
            lm.addBook(new EBook("E1", "Digital Fortress", "Dan Brown", "http://download.example/digital-fortress"));

            //user U1 borrows hardCopy book B1
            lm.borrowBook("U1", "B1");
            System.out.println("U1 borrowed B1");

            try {
                lm.borrowBook("U2", "B1");
            } catch (BookNotAvailableException e) {
                System.out.println("U2 added to waiting list for B1");
            }

            lm.returnBook("U1", "B1");
            System.out.println("U1 returned B1; U2 should have it");

            System.out.println("Last borrowed:");
            for (Book b : lm.getLastBorrowed(5)) {
                System.out.println("  " + b);
            }

            lm.save();
            System.out.println("Library saved to files.");

        } catch (Exception e) {
            System.err.println("Library error: " + e.getMessage());
        }
    }
}

