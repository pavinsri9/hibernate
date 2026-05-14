package com.pavin.springSecurityEx;

import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.web.csrf.CsrfToken;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import java.util.ArrayList;
import java.util.List;


@RestController
public class studentController {

    private List<Student> students = new ArrayList<>(List.of(
            new Student(1,"pavin",84),
            new Student(2,"sanjay",90),
            new Student(3,"aswin",99)
    ));

    @GetMapping("/students")
    public ResponseEntity<List<Student>> getStudent ()
    {
        return new ResponseEntity<>(students, HttpStatus.OK);
    }

    @GetMapping("/csrf-token")
    public CsrfToken csrfToken(HttpServletRequest request)
    {
        return (CsrfToken) request.getAttribute("_csrf");
    }

    @PostMapping("/students")
    public ResponseEntity<Student> addStudent(@RequestBody Student student)
    {
        students.add(student);
        Student student1;
        return new ResponseEntity<>(student,HttpStatus.OK);
    }
}
