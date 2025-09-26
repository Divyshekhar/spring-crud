package com.divyshekhar.bookCrud.controller;

import com.divyshekhar.bookCrud.model.Book;
import com.divyshekhar.bookCrud.repo.BookRepo;
import org.apache.coyote.Response;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.*;

@RestController
public class BookController {
    private final BookRepo bookRepo;
    public BookController(BookRepo bookRepo){
        this.bookRepo = bookRepo;
    }

    @GetMapping("/all")
    public ResponseEntity<List<Book>> getAllBooks(){
        try{
            List<Book> bookList = new ArrayList<>(bookRepo.findAll());
            if(bookList.isEmpty()){
                return new ResponseEntity<>(HttpStatus.NO_CONTENT);
            }
            return new ResponseEntity<>(bookList, HttpStatus.OK);
        }catch(Exception ex){
            return new ResponseEntity<>(HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }
    @GetMapping("/book/{id}")
    public ResponseEntity<Book>  getBookById(@PathVariable Long id){
      Optional<Book> found = bookRepo.findById(id);
      if(found.isPresent()){
          return new ResponseEntity<>(found.get(), HttpStatus.OK);
      }
    return new ResponseEntity<>(HttpStatus.NOT_FOUND);
    }

    @PostMapping("/add")
    public ResponseEntity<Book>addBook (@RequestBody Book book){
        Book saved = bookRepo.save(book);
        return new ResponseEntity<>(saved, HttpStatus.OK);
    }

    @PostMapping("/update/{id}")
    public ResponseEntity<Book> updateBookById(@PathVariable Long id, @RequestBody Book book){
        Optional<Book> found = bookRepo.findById(id);
        if(found.isPresent()){
            Book updatedBook = found.get();
            updatedBook.setTitle(book.getTitle());
            updatedBook.setAuthor(book.getAuthor());
            bookRepo.save(updatedBook);
            return new ResponseEntity<>(updatedBook, HttpStatus.OK);
        }
        return new ResponseEntity<>(HttpStatus.INTERNAL_SERVER_ERROR);
    }


    @DeleteMapping("/delete/{id}")
    public ResponseEntity<Map<String, String>> deleteBookById(@PathVariable Long id){
        Optional<Book> found = bookRepo.findById(id);
        Map<String, String> response = new HashMap<>();
        if(found.isPresent()){
            Book toDelete = found.get();
            bookRepo.deleteById(id);
            response.put("message", "Deleted the book with id"+id);
            return new ResponseEntity<>(response, HttpStatus.OK);
        }
        response.put("message", "No books related to this id"+id);
        return new ResponseEntity<>(response, HttpStatus.NO_CONTENT);
    }
}
