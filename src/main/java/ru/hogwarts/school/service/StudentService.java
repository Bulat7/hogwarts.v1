package ru.hogwarts.school.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import ru.hogwarts.school.model.Student;
import ru.hogwarts.school.repository.StudentRepository;

import java.util.*;

@Service
public class StudentService {

    private static final Logger logger = LoggerFactory.getLogger(StudentService.class);

    private final StudentRepository studentRepository;

    @Autowired
    public StudentService(StudentRepository studentRepository) {
        this.studentRepository = studentRepository;
    }

    public Student createStudent(Student student) {
        logger.info("Was invoked method for create student");
        return studentRepository.save(student);
    }

    public Student findStudent(long id) {
        logger.info("Was invoked method for find student");
        return studentRepository.findById(id).orElse(null);
    }

    public Student editStudent(Student student, Long id) {
        logger.info("Was invoked method for edit student");
        if(student.getId() == null || !studentRepository.existsById(id)) {
            logger.warn("Student with id - {} dont found", id);
            return null;
        }
        student.setId(id);
        return studentRepository.save(student);

    }

    public void deleteStudent(long id) {
        logger.info("Was invoked method for delete student");
        studentRepository.deleteById(id);
    }

    public Collection<Student> getStudentsByAge(String ageLimit) {
        logger.info("Was invoked method for search student by age");
        return studentRepository.findByAge(ageLimit);
    }

    public Collection<Student> getAllStudentInAgeBetween(Long min, Long max) {
        logger.info("Was invoked method for get all student between age - min and max");
        return studentRepository.findByAgeBetween(min, max);
    }

    public Collection<Student> findStudentsByFacultyId(Long facultyId) {
        logger.info("Was invoked method for search student by faculty id");
        return studentRepository.findByFaculty_Id(facultyId);
    }

    public Integer getAllStudentsCount() {
        logger.info("Was invoked method for get all student count");
        return studentRepository.getAllStudentsCount();
    }

    public Double getAverageAgeOfStudents() {
        logger.info("Was invoked method for calculate average age of students");
        return studentRepository.getAverageAgeOfStudents();
    }

    public Collection<Student> getLastFiveStudents() {
        logger.info("Was invoked method for get last five students from repository");
        return studentRepository.getLastFiveStudents();
    }

    public Collection<Student> getStudentByName(String name) {
        logger.info("Was invoked method for search student by name");
        return studentRepository.findByName(name);
    }
}
