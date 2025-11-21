package library;

public class HardCopyBook extends Book {
    private int copiesAvailable;

    public HardCopyBook(String id, String title, String author, int copiesAvailable) {
        super(id, title, author);
        this.copiesAvailable = copiesAvailable;
    }

    public int getCopiesAvailable() {
        return copiesAvailable;
    }

    public void setCopiesAvailable(int copiesAvailable) {
        this.copiesAvailable = copiesAvailable;
    }

    @Override
    public String getType() {
        return "HARD";
    }

    @Override
    public String toCSV() {
        return getType() + "," + id + "," + title + "," + author + "," + copiesAvailable;
    }

    public static HardCopyBook fromCSV(String[] parts) {
        String id = parts[1];
        String title = parts[2];
        String author = parts[3];
        int copies = Integer.parseInt(parts[4]);
        return new HardCopyBook(id, title, author, copies);
    }
}

