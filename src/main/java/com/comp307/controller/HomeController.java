package com.comp307.controller;


import com.comp307.model.Book;
import com.comp307.service.BookService;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.Arrays;
import java.util.List;

@Controller
public class HomeController {
    
    private final BookService bookService;
    
    private final List<String> categories = Arrays.asList(
        "Fiction", "Non-Fiction", "Science", "Technology", 
        "History", "Biography", "Business", "Self-Help",
        "Programming", "Science Fiction", "Mystery", "Romance"
    );
    
    public HomeController(BookService bookService) {
        this.bookService = bookService;
    }
    
    @GetMapping("/")
    public String listBooks(Model model) {
        List<Book> books = bookService.getAllBooks();
        model.addAttribute("books", books);
        model.addAttribute("totalBooks", books.size());
        return "list";
    }
    
    @GetMapping("/books")
    public String listBooksAlt(Model model) {
        return listBooks(model);
    }
    
    @GetMapping("/books/new")
    public String showAddForm(Model model) {
        model.addAttribute("book", new Book());
        model.addAttribute("categories", categories);
        return "add";
    }
    
    @PostMapping("/books/save")
    public String saveBook(@Valid @ModelAttribute Book book, 
                          BindingResult result, 
                          Model model,
                          RedirectAttributes redirectAttributes) {
        if (result.hasErrors()) {
            model.addAttribute("categories", categories);
            return "add";
        }
        
        try {
            bookService.createBook(book);
            redirectAttributes.addFlashAttribute("successMessage", "Book added successfully!");
        } catch (IllegalArgumentException e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
        }
        
        return "redirect:/";
    }
    
    @GetMapping("/books/edit/{id}")
    public String showEditForm(@PathVariable Long id, Model model) {
        Book book = bookService.getBookById(id)
            .orElseThrow(() -> new IllegalArgumentException("Invalid book Id:" + id));
        model.addAttribute("book", book);
        model.addAttribute("categories", categories);
        return "edit";
    }
    
    @PostMapping("/books/update/{id}")
    public String updateBook(@PathVariable Long id, 
                            @Valid @ModelAttribute Book book,
                            BindingResult result,
                            Model model,
                            RedirectAttributes redirectAttributes) {
        if (result.hasErrors()) {
            book.setId(id);
            model.addAttribute("categories", categories);
            return "edit";
        }
        
        try {
            bookService.updateBook(id, book);
            redirectAttributes.addFlashAttribute("successMessage", "Book updated successfully!");
        } catch (IllegalArgumentException e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
        }
        
        return "redirect:/";
    }
    
    @GetMapping("/books/delete/{id}")
    public String deleteBook(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            bookService.deleteBook(id);
            redirectAttributes.addFlashAttribute("successMessage", "Book deleted successfully!");
        } catch (IllegalArgumentException e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
        }
        return "redirect:/";
    }
    
    @GetMapping("/books/search")
    public String searchBooks(@RequestParam String keyword, Model model) {
        List<Book> books = bookService.searchByTitle(keyword);
        if (books.isEmpty()) {
            books = bookService.searchByAuthor(keyword);
        }
        model.addAttribute("books", books);
        model.addAttribute("totalBooks", books.size());
        model.addAttribute("keyword", keyword);
        return "list";
    }
}
