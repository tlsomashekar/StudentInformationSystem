package library;

import java.io.*;
import java.util.*;

public class LibraryManager {
    private final File booksFile;
    private final File usersFile;

    private final GenericCollection<Book> books = new GenericCollection<>();
    private final GenericCollection<User> users = new GenericCollection<>();

    // Track borrowed books: map bookId -> userId
    private final Map<String, String> borrowed = new HashMap<>();

    // Waiting lists per book
    private final Map<String, Queue<String>> waitingLists = new HashMap<>();

    // Stack of last borrowed bookIds
    private final Deque<String> lastBorrowedStack = new ArrayDeque<>();

    public LibraryManager(String booksPath, String usersPath) {
        this.booksFile = new File(booksPath);
        this.usersFile = new File(usersPath);
    }

    // Load books and users from files
    public void load() throws IOException {
        loadBooks();
        loadUsers();
    }

    private void loadBooks() throws IOException {
        if (!booksFile.exists()) return;
        try (BufferedReader br = new BufferedReader(new FileReader(booksFile))) {
            String line;
            while ((line = br.readLine()) != null) {
                if (line.trim().isEmpty()) continue;
                String[] parts = line.split(",");
                try {
                    if (parts[0].equals("HARD")) {
                        HardCopyBook b = HardCopyBook.fromCSV(parts);
                        books.add(b.getId(), b);
                    } else if (parts[0].equals("EBOOK")) {
                        EBook e = EBook.fromCSV(parts);
                        books.add(e.getId(), e);
                    }
                } catch (Exception e) {
                    // skip invalid lines
                }
            }
        }
    }

    private void loadUsers() throws IOException {
        if (!usersFile.exists()) return;
        try (BufferedReader br = new BufferedReader(new FileReader(usersFile))) {
            String line;
            while ((line = br.readLine()) != null) {
                if (line.trim().isEmpty()) continue;
                User u = User.fromCSV(line);
                users.add(u.getId(), u);
            }
        }
    }

    // Persist books and users
    public void save() throws IOException {
        saveBooks();
        saveUsers();
    }

    private void saveBooks() throws IOException {
        try (BufferedWriter bw = new BufferedWriter(new FileWriter(booksFile, false))) {
            for (Book b : books.values()) {
                bw.write(b.toCSV());
                bw.newLine();
            }
        }
    }

    private void saveUsers() throws IOException {
        try (BufferedWriter bw = new BufferedWriter(new FileWriter(usersFile, false))) {
            for (User u : users.values()) {
                bw.write(u.toCSV());
                bw.newLine();
            }
        }
    }

    public void addBook(Book book) {
        //add book to collection
        books.add(book.getId(), book);
    }

    public void addUser(User user) {
        //add user to collection
        users.add(user.getId(), user);
    }

    // Borrow: if book available, decrease copies or allow e-book; else add to waiting list
    public void borrowBook(String userId, String bookId) throws LibraryException {
        //check user is valid or registered or present
        if (!users.contains(userId)) throw new LibraryException("Unknown user: " + userId);
        //check book is valid or available
        if (!books.contains(bookId)) throw new LibraryException("Unknown book: " + bookId);

        //get book details using bookId
        Book b = books.get(bookId);
        if (b instanceof EBook) { // check whether book is e-book
            // e-books unlimited
            borrowed.put(bookId + "#" + UUID.randomUUID().toString(), userId); // unique key per borrow
            // pushing bookId to last borrowed stack
            lastBorrowedStack.push(bookId);
            //exit method
            return;
        }

        //object casting to HardCopyBook from Book
        HardCopyBook hb = (HardCopyBook) b;
        if (hb.getCopiesAvailable() > 0) { // check whether copies are available it should be greater than 0 or atleast 1
            //update copies available or reduce copies by 1
            hb.setCopiesAvailable(hb.getCopiesAvailable() - 1);
            //update user borrow details in map
            borrowed.put(bookId + "#" + userId, userId);
            // pushing bookId to last borrowed stack
            lastBorrowedStack.push(bookId);
        } else {
            //books are not available so moving user to waiting list
            // add to waiting list
            waitingLists.computeIfAbsent(bookId, k -> new ArrayDeque<>()).add(userId);

            // throwing exception
            throw new BookNotAvailableException("No copies available. Added user to waiting list.");
        }
    }

    // Return: if waiting list exists, give to next user; else increase copies
    public void returnBook(String userId, String bookId) throws LibraryException {
        if (!users.contains(userId)) throw new LibraryException("Unknown user: " + userId);
        if (!books.contains(bookId)) throw new LibraryException("Unknown book: " + bookId);

        // find borrowed key
        String foundKey = null;
        // iterate through borrowed map to find the correct key
        for (String key : borrowed.keySet()) {
            //match bookId and userId with borrowed data
            if (key.startsWith(bookId + "#") && borrowed.get(key).equals(userId)) {
                foundKey = key; // assign found key
                break;
            }
        }

        // if user or book not found in borrowed map, throw exception
        if (foundKey == null) throw new BookNotBorrowedException("This user did not borrow this book.");

        //remove user borrow entry from map
        borrowed.remove(foundKey);

        //check any user is waiting for this book
        Queue<String> q = waitingLists.get(bookId);
        if (q != null && !q.isEmpty()) {
            String nextUser = q.poll();
            // skip any waiting entries for users that no longer exist
            while (nextUser != null && !users.contains(nextUser)) {
                nextUser = q.poll();
            }

            if (nextUser != null) {
                // Directly assign the returned copy to the next waiting user
                Book returnedBook = books.get(bookId);
                if (returnedBook instanceof EBook) {
                    // e-book: add a unique borrow entry
                    borrowed.put(bookId + "#" + UUID.randomUUID().toString(), nextUser);
                    lastBorrowedStack.push(bookId);
                } else if (returnedBook instanceof HardCopyBook) {
                    // hard copy: assign the returned copy to the next waiting user
                    borrowed.put(bookId + "#" + nextUser, nextUser);
                    lastBorrowedStack.push(bookId);
                    // copiesAvailable remains unchanged because returned copy was reassigned
                }
            } else {
                // no valid waiting users remained -> increment available copies
                Book b = books.get(bookId);
                if (b instanceof HardCopyBook) {
                    HardCopyBook hb = (HardCopyBook) b;
                    hb.setCopiesAvailable(hb.getCopiesAvailable() + 1);
                }
            }
        } else {
            Book b = books.get(bookId);
            if (b instanceof HardCopyBook) {
                HardCopyBook hb = (HardCopyBook) b;
                hb.setCopiesAvailable(hb.getCopiesAvailable() + 1);
            }
        }
    }

    public List<Book> getLastBorrowed(int n) {
        List<Book> result = new ArrayList<>();
        Iterator<String> it = lastBorrowedStack.iterator();
        int count = 0;
        while (it.hasNext() && count < n) {
            String bookId = it.next();
            Book b = books.get(bookId);
            if (b != null) result.add(b);
            count++;
        }
        return result;
    }

    public Queue<String> getWaitingList(String bookId) {
        return waitingLists.getOrDefault(bookId, new ArrayDeque<>());
    }

    public Map<String, String> getBorrowedMap() {
        return borrowed;
    }
}
