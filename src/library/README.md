# Digital Library (package `library`)

Location: `src/library/`

What this contains
- Book (abstract)
- HardCopyBook (hard copies with available counts)
- EBook (digital copy with download link)
- User (simple user record)
- GenericCollection<T> (small generic map-backed collection)
- LibraryManager (core logic: borrow/return, waiting lists, last-borrowed stack, persistence)
- LibraryException, BookNotAvailableException, BookNotBorrowedException
- LibraryMain (a small demo runner)

How it persists
- `LibraryManager.save()` writes the current books and users to text files in the project root by default:
  - `books.txt`
  - `users.txt`

Quick compile & run (Windows, cmd.exe)
- Compile everything (project root) and include the package sources:

```cmd
javac -d out src\*.java src\library\*.java
```

- Run the library demo (the packaged main):

```cmd
java -cp out library.LibraryMain
```

Notes & troubleshooting
- The `library` classes are declared with `package library;` and therefore must be located on the classpath under the `library` package path when compiled (the `javac -d out` command above produces `out/library/*.class`).
- `LibraryMain` writes `books.txt` and `users.txt` to the current working directory (project root when run as shown). You can change the paths in `LibraryMain` or `LibraryManager` constructor to use a different folder.
- If you move the package files, maintain the package directory structure (for example, `src/library/Book.java` must contain `package library;`).

Suggestions / next steps
- Add unit tests for `LibraryManager` to validate waiting-list, borrow/return edge cases.
- Consider switching persistence to CSV with headers or to a small binary/JSON format for more robustness.
- If you want an interactive CLI, I can add a simple menu-driven runner that calls `LibraryManager` methods.

