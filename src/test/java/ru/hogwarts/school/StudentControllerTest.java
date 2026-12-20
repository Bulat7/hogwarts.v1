package ru.hogwarts.school;

import org.assertj.core.api.Assertions;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.resttestclient.TestRestTemplate;
import org.springframework.boot.resttestclient.autoconfigure.AutoConfigureTestRestTemplate;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import ru.hogwarts.school.controller.StudentController;
import ru.hogwarts.school.model.Faculty;
import ru.hogwarts.school.model.Student;



@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@AutoConfigureTestRestTemplate
public class StudentControllerTest {

    @LocalServerPort
    private int port;

    @Autowired
    private StudentController studentController;

    @Autowired
    private TestRestTemplate restTemplate;

    @Test
    void contextLoads() throws Exception {
        Assertions.assertThat(studentController).isNotNull();
    }

    @Test
    public void testStudentIsNotNull() throws Exception {
        Assertions
                .assertThat(this.restTemplate.getForObject("http://localhost:" + port + "/student/1", String.class))
                .isNotNull();
    }

    @Test
    public void testPostCreateStudent() throws Exception {
        Student student = new Student();
        student.setAge("14");
        student.setName("Bill");
        Student createdStudent = this.restTemplate.postForObject("http://localhost:" + port + "/student", student, Student.class);

        Assertions
                .assertThat(createdStudent)
                .isNotNull();

        Assertions
                .assertThat(createdStudent.getName())
                .isEqualTo("Bill");

        Assertions
                .assertThat(createdStudent.getId())
                .isNotNull();

        this.restTemplate.delete("http://localhost:" + port + "/student/" + createdStudent.getId());
    }

    @Test
    public void testPutEditStudent() throws Exception {
        Student student = new Student();
        student.setAge("14");
        student.setName("Bill");
        Student editedStudent = this.restTemplate.postForObject("http://localhost:" + port + "/student", student, Student.class);
        Assertions
                .assertThat(editedStudent)
                .isNotNull();

        Assertions
                .assertThat(editedStudent.getName())
                .isEqualTo("Bill");

        editedStudent.setName("Tom");
        this.restTemplate.put("http://localhost:" + port + "/student/" + editedStudent.getId(), editedStudent);

        Student studentFromBase = this.restTemplate.getForObject("http://localhost:" + port + "/student/" + editedStudent.getId(), Student.class);

        Assertions
                .assertThat(studentFromBase)
                .isNotNull();
        Assertions
                .assertThat(studentFromBase.getName())
                .isEqualTo("Tom");

        this.restTemplate.delete("http://localhost:" + port + "/student/" + editedStudent.getId());
    }

    @Test
    public void testDeleteStudent() throws Exception {
        Student student = new Student();
        student.setName("Bill");
        student.setAge("14");
        Student createdStudent = this.restTemplate.postForObject("http://localhost:" + port + "/student", student, Student.class);

        this.restTemplate.delete("http://localhost:" + port + "/student/" + createdStudent.getId());


        ResponseEntity<String> response = this.restTemplate.getForEntity("http://localhost:" + port + "/student/" + createdStudent.getId(), String.class);
        Assertions
                .assertThat(response.getStatusCode())
                .isEqualTo(HttpStatus.NOT_FOUND);
    }

    @Test
    public void testGetStudentsByAge() throws Exception {
        Student student1 = new Student();
        student1.setName("Bill");
        student1.setAge("14");
        Student addedStudent1 = this.restTemplate.postForObject("http://localhost:" + port + "/student", student1, Student.class);

        Student student2 = new Student("Tom", "14");
        Student addedStudent2 = this.restTemplate.postForObject("http://localhost:" + port + "/student", student2, Student.class);

        Student[] searchedStudents = this.restTemplate.getForObject("http://localhost:" + port + "/student?age=14", Student[].class);
        Assertions
                .assertThat(searchedStudents)
                .contains(addedStudent1)
                .contains(addedStudent2);
        this.restTemplate.delete("http://localhost:" + port + "/student/" + addedStudent1.getId());
        this.restTemplate.delete("http://localhost:" + port + "/student/" + addedStudent2.getId());

    }

    @Test
    public void testGetStudentInAgeBetween() throws Exception {
        Student student1 = new Student("Bill", "11");
        Student addedStudent1 = this.restTemplate.postForObject("http://localhost:" + port + "/student", student1, Student.class);

        Student student2 = new Student("Tom", "14");
        Student addedStudent2 = this.restTemplate.postForObject("http://localhost:" + port + "/student", student2, Student.class);

        Student student3 = new Student("Kim", "16");
        Student addedStudent3 = this.restTemplate.postForObject("http://localhost:" + port + "/student", student3, Student.class);

        Student[] searchedStudents = this.restTemplate.getForObject("http://localhost:" + port + "/student?min=10&max=15", Student[].class);
        Assertions
                .assertThat(searchedStudents)
                .contains(addedStudent1)
                .contains(addedStudent2)
                .doesNotContain(addedStudent3);
        this.restTemplate.delete("http://localhost:" + port + "/student/" + addedStudent1.getId());
        this.restTemplate.delete("http://localhost:" + port + "/student/" + addedStudent2.getId());
        this.restTemplate.delete("http://localhost:" + port + "/student/" + addedStudent3.getId());
    }

    @Test
    public void testGetStudentsOfFaculty() throws Exception {
        Faculty faculty = new Faculty(null,"testFaculty","purple");
        Faculty testFaculty = this.restTemplate.postForObject("http://localhost:" + port + "/faculty", faculty, Faculty.class);

        Student student1 = new Student("Bill", "11");
        student1.setFaculty(testFaculty);
        Student addedStudent1 = this.restTemplate.postForObject("http://localhost:" + port + "/student", student1, Student.class);

        Student student2 = new Student("Tom", "14");
        student2.setFaculty(testFaculty);
        Student addedStudent2 = this.restTemplate.postForObject("http://localhost:" + port + "/student", student2, Student.class);

        Student student3 = new Student("Kim", "16");
        Student addedStudent3 = this.restTemplate.postForObject("http://localhost:" + port + "/student", student3, Student.class);

        Student[] searchedFacultyStudents = this.restTemplate.getForObject("http://localhost:" + port + "/student/faculty/" + testFaculty.getId(), Student[].class);

        Assertions
                .assertThat(searchedFacultyStudents)
                .contains(addedStudent1)
                .contains(addedStudent2);

        this.restTemplate.delete("http://localhost:" + port + "/student/" + addedStudent1.getId());
        this.restTemplate.delete("http://localhost:" + port + "/student/" + addedStudent2.getId());
        this.restTemplate.delete("http://localhost:" + port + "/student/" + addedStudent3.getId());
        this.restTemplate.delete("http://localhost:" + port + "/faculty/" + testFaculty.getId());

    }

}