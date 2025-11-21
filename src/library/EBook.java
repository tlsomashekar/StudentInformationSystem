package library;

public class EBook extends Book {
    private String downloadLink;

    public EBook(String id, String title, String author, String downloadLink) {
        super(id, title, author);
        this.downloadLink = downloadLink;
    }

    public String getDownloadLink() {
        return downloadLink;
    }

    @Override
    public String getType() {
        return "EBOOK";
    }

    @Override
    public String toCSV() {
        return getType() + "," + id + "," + title + "," + author + "," + downloadLink;
    }

    public static EBook fromCSV(String[] parts) {
        String id = parts[1];
        String title = parts[2];
        String author = parts[3];
        String link = parts[4];
        return new EBook(id, title, author, link);
    }
}

