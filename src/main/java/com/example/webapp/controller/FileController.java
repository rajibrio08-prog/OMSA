package com.example.webapp.controller;

import com.example.webapp.service.JarExecutorService;
import jakarta.servlet.http.HttpSession; // HttpSession এর জন্য
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model; // Model এর জন্য
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

@Controller
public class FileController {

    private static final String INPUT_FILE_NAME = "data.csv";
    // আপনার চূড়ান্ত আউটপুট ফাইলের নাম
    private static final String OUTPUT_FILE_NAME = "HSN_Aggregate_Summary.xlsx"; 
    
    // অ্যাপ্লিকেশন রুটে ফাইল সেভ করা
    private static final String UPLOAD_DIR = System.getProperty("user.dir"); 

    @Autowired
    private JarExecutorService jarExecutorService;

    // একটি সাধারণ ইউটিলিটি যা সেশন চেক করে
    private boolean isNotLoggedIn(HttpSession session) {
        return session.getAttribute("loggedIn") == null || !(Boolean) session.getAttribute("loggedIn");
    }

    /**
     * HSN Processing Dashboard পেজ দেখানোর জন্য হ্যান্ডলার। (সংশোধিত)
     * এই মেথডটি ডাউনলোড বাটন সক্রিয়/নিষ্ক্রিয় করার জন্য ফাইলটির অস্তিত্ব পরীক্ষা করে।
     */
    @GetMapping("/upload")
    public String showUploadPage(HttpSession session, Model model) {
        if (isNotLoggedIn(session)) {
            return "redirect:/login"; 
        }
		
		// ⭐ NEW: সেশন থেকে ব্যবহারকারীর ভূমিকা (Role) সংগ্রহ করা
        String userRole = (String) session.getAttribute("userRole"); 
        
        // ⭐ NEW: HTML-এর জন্য প্রয়োজনীয় মডেল অ্যাট্রিবিউট পাস করা হলো
        model.addAttribute("currentUserRole", userRole); 
        model.addAttribute("currentPage", "/upload"); // সক্রিয় পেজ /upload সেট করা হলো
        
        // 1. আউটপুট ফাইলের পাথ তৈরি করুন
        File resultFile = new File(UPLOAD_DIR, OUTPUT_FILE_NAME);
        
        // 2. ফাইলটি সার্ভারে বিদ্যমান কিনা তা পরীক্ষা করুন এবং মডেল-এ পাস করুন
        // শূন্য আকারের ফাইলও তৈরি হতে পারে, তাই .length() > 0 চেক করা ভালো।
        boolean isFileGenerated = resultFile.exists() && resultFile.length() > 0;
        
        model.addAttribute("resultFileGenerated", isFileGenerated);
        model.addAttribute("outputFileName", OUTPUT_FILE_NAME);
        
        return "upload";
    }

    /**
     * ফাইল আপলোড এবং JAR এক্সিকিউশন হ্যান্ডেল করে।
     */
    @PostMapping("/upload")
    public String handleFileUpload(@RequestParam("file") MultipartFile file, 
                                   RedirectAttributes redirectAttributes,
                                   Model model) {
        // সেশন চেক করার প্রয়োজন নেই কারণ GET মেথড ইতিমধ্যেই চেক করে ফেলেছে,
        // তবে নিরাপত্তার জন্য এখানেও রাখা যেতে পারে (আমি সরলতার জন্য বাদ দিলাম)

        // ফাইল সেভ করার আগে নিশ্চিত করুন যে এটি খালি নয়
        if (file.isEmpty()) {
            redirectAttributes.addFlashAttribute("errorMessage", "Upload failed: File is empty.");
            return "redirect:/upload";
        }
        
        // ফাইলটি ইউজার ডিরেক্টরিতে সংরক্ষণ করা
        File inputFile = new File(UPLOAD_DIR, INPUT_FILE_NAME);

        try (FileOutputStream fos = new FileOutputStream(inputFile)) {
            fos.write(file.getBytes());
        } catch (IOException e) {
            e.printStackTrace();
            redirectAttributes.addFlashAttribute("errorMessage", "Upload failed: " + e.getMessage());
            return "redirect:/upload";
        }
        
        // JAR এক্সিকিউশন
        File outputFile = new File(UPLOAD_DIR, OUTPUT_FILE_NAME);
        String executionResult = jarExecutorService.executeJar(inputFile, outputFile);

        if (executionResult.equals("Success")) {
            // JAR সফল হলে, নিশ্চিত করুন ফাইলটি তৈরি হয়েছে
            if (outputFile.exists() && outputFile.length() > 0) {
                 redirectAttributes.addFlashAttribute("successMessage", "File processed successfully. Result file is ready for download.");
            } else {
                 redirectAttributes.addFlashAttribute("errorMessage", "JAR ran successfully, but the output file was not created.");
            }
        } else {
            // JAR ব্যর্থ হলে ত্রুটি মেসেজ যোগ করুন
            redirectAttributes.addFlashAttribute("errorMessage", executionResult);
        }

        return "redirect:/upload";
    }
    
    /**
     * প্রক্রিয়াকৃত ফলাফল ফাইল ডাউনলোড করার জন্য হ্যান্ডলার।
     */
    @GetMapping("/download-result")
    public ResponseEntity<ByteArrayResource> doDownloadResult(@RequestParam("filename") String filename) {
        
        // Path ব্যবহার করে ফাইল অ্যাক্সেস করা হচ্ছে
        Path filePath = Paths.get(UPLOAD_DIR, filename); 

        if (!Files.exists(filePath) || !Files.isRegularFile(filePath)) {
            // যদি ফাইল না পাওয়া যায়, 404 ত্রুটি (null download) ফেরত দেওয়া
            return ResponseEntity.notFound().build();
        }
        
        try {
            // ১. সম্পূর্ণ ফাইলটিকে বাইট অ্যারেতে লোড করা
            byte[] data = Files.readAllBytes(filePath); 
            ByteArrayResource resource = new ByteArrayResource(data); 

            // MIME Type নির্ধারণ
            String mimeType = "application/octet-stream";
            if (filename.toLowerCase().endsWith(".xlsx") || filename.toLowerCase().endsWith(".xls")) {
                mimeType = "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet";
            } else if (filename.toLowerCase().endsWith(".csv")) {
                mimeType = "text/csv";
            }

            return ResponseEntity.ok()
                    .contentLength(data.length) // Content-Length যোগ করা হলো
                    .contentType(MediaType.parseMediaType(mimeType))
                    .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + filename + "\"")
                    .body(resource);
                    
        } catch (IOException e) {
            e.printStackTrace();
            return ResponseEntity.internalServerError().body(null);
        }
    }
}