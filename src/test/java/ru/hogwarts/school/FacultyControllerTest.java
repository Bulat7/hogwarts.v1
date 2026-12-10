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
import ru.hogwarts.school.controller.FacultyController;
import ru.hogwarts.school.model.Faculty;
import ru.hogwarts.school.model.Student;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@AutoConfigureTestRestTemplate
public class FacultyControllerTest {

    @LocalServerPort
    private int port;

    @Autowired
    FacultyController facultyController;

    @Autowired
    private TestRestTemplate restTemplate;

    @Test
    void contextLoads() throws Exception {
        Assertions.assertThat(facultyController).isNotNull();
    }

    @Test
    public void testGetFacultyInfo() throws Exception {
        Faculty faculty = new Faculty(null, "testFaculty", "purple");
        Faculty createdFaculty = this.restTemplate.postForObject("http://localhost:" + port + "/faculty", faculty, Faculty.class);
        Faculty searchedFaculty = this.restTemplate.getForObject("http://localhost:" + port + "/faculty/" + createdFaculty.getId(), Faculty.class);
        Assertions
                .assertThat(searchedFaculty).isEqualTo(createdFaculty);

        this.restTemplate.delete("http://localhost:" + port + "/faculty/" + createdFaculty.getId());
    }

    @Test
    public void testCreateFaculty() throws Exception {
        Faculty faculty = new Faculty(null, "testFaculty", "purple");
        Faculty createdFaculty = this.restTemplate.postForObject("http://localhost:" + port + "/faculty", faculty, Faculty.class);
        Faculty searchedFaculty = this.restTemplate.getForObject("http://localhost:" + port + "/faculty/" + createdFaculty.getId(), Faculty.class);
        Assertions
                .assertThat(searchedFaculty.getName())
                .isEqualTo("testFaculty");
        Assertions
                .assertThat(searchedFaculty.getId())
                .isEqualTo(createdFaculty.getId());
        Assertions
                .assertThat(searchedFaculty.getColor())
                .isEqualTo("purple");
        this.restTemplate.delete("http://localhost:" + port + "/faculty/" + createdFaculty.getId());
    }

    @Test
    public void testEditFaculty() throws Exception {
        Faculty faculty = new Faculty(null, "testFaculty", "purple");
        Faculty createdFaculty = this.restTemplate.postForObject("http://localhost:" + port + "/faculty", faculty, Faculty.class);
        Assertions
                .assertThat(createdFaculty)
                .isNotNull();
        Assertions
                .assertThat(createdFaculty.getName())
                .isEqualTo("testFaculty");
        createdFaculty.setName("newTestFaculty");
        createdFaculty.setColor("brown");

        this.restTemplate.put("http://localhost:" + port + "/faculty/" + createdFaculty.getId(), createdFaculty);
        Faculty facultyFromBase = this.restTemplate.getForObject("http://localhost:" + port + "/faculty/" + createdFaculty.getId(), Faculty.class);
                Assertions
                        .assertThat(facultyFromBase)
                        .isNotNull();
                Assertions
                        .assertThat(facultyFromBase.getName())
                        .isEqualTo("newTestFaculty");
                Assertions
                        .assertThat(facultyFromBase.getColor())
                        .isEqualTo("brown");

        this.restTemplate.delete("http://localhost:" + port + "/faculty/" + createdFaculty.getId());
    }
    @Test
    public void testDeleteFaculty() throws Exception {
        Faculty faculty = new Faculty(null, "testFaculty", "purple");
        Faculty createdFaculty = this.restTemplate.postForObject("http://localhost:" + port + "/faculty", faculty, Faculty.class);
        Assertions
                .assertThat(createdFaculty)
                .isNotNull();
        Assertions
                .assertThat(createdFaculty.getName())
                .isEqualTo("testFaculty");
        this.restTemplate.delete("http://localhost:" + port + "/faculty/" + createdFaculty.getId());
        ResponseEntity<String> response = this.restTemplate.getForEntity("http://localhost:" + port + "/faculty/" + createdFaculty.getId(), String.class);
        Assertions
                .assertThat(response.getStatusCode())
                .isEqualTo(HttpStatus.NOT_FOUND);
    }

    @Test
    public void testGetFacultyByColor() throws Exception {
        Faculty faculty1 = new Faculty(null, "testFaculty1", "purple");
        Faculty createdFaculty1 = this.restTemplate.postForObject("http://localhost:" + port + "/faculty", faculty1, Faculty.class);

        Faculty faculty2 = new Faculty(null, "testFaculty2", "white");
        Faculty createdFaculty2 = this.restTemplate.postForObject("http://localhost:" + port + "/faculty", faculty2, Faculty.class);

        Faculty faculty3 = new Faculty(null, "testFaculty3", "white");
        Faculty createdFaculty3 = this.restTemplate.postForObject("http://localhost:" + port + "/faculty", faculty3, Faculty.class);

        Faculty[] searchedFaculty = this.restTemplate.getForObject("http://localhost:" + port + "/faculty?color=white", Faculty[].class);

        Assertions
                .assertThat(searchedFaculty)
                .doesNotContain(createdFaculty1)
                .contains(createdFaculty2)
                .contains(createdFaculty3);

        this.restTemplate.delete("http://localhost:" + port + "/faculty/" + createdFaculty1.getId());
        this.restTemplate.delete("http://localhost:" + port + "/faculty/" + createdFaculty2.getId());
        this.restTemplate.delete("http://localhost:" + port + "/faculty/" + createdFaculty3.getId());
    }

    @Test
    public void testGetFacultyByName() throws Exception {
        Faculty faculty1 = new Faculty(null, "testFaculty1", "purple");
        Faculty createdFaculty1 = this.restTemplate.postForObject("http://localhost:" + port + "/faculty", faculty1, Faculty.class);

        Faculty faculty2 = new Faculty(null, "testFaculty2", "white");
        Faculty createdFaculty2 = this.restTemplate.postForObject("http://localhost:" + port + "/faculty", faculty2, Faculty.class);

        Faculty faculty3 = new Faculty(null, "testFaculty3", "black");
        Faculty createdFaculty3 = this.restTemplate.postForObject("http://localhost:" + port + "/faculty", faculty3, Faculty.class);

        Faculty[] searchedFaculty = this.restTemplate.getForObject("http://localhost:" + port + "/faculty?name=testFaculty2", Faculty[].class);

        Assertions
                .assertThat(searchedFaculty)
                .doesNotContain(createdFaculty1)
                .contains(createdFaculty2)
                .doesNotContain(createdFaculty3);

        this.restTemplate.delete("http://localhost:" + port + "/faculty/" + createdFaculty1.getId());
        this.restTemplate.delete("http://localhost:" + port + "/faculty/" + createdFaculty2.getId());
        this.restTemplate.delete("http://localhost:" + port + "/faculty/" + createdFaculty3.getId());
    }
    @Test
    public void testGetStudentsFaculty() throws Exception {
        Faculty faculty = new Faculty(null, "testFaculty", "purple");
        Faculty testFaculty = this.restTemplate.postForObject("http://localhost:" + port + "/faculty", faculty, Faculty.class);


        Student student1 = new Student("Bill", "11");
        student1.setFaculty(testFaculty);
        Student addedStudent = this.restTemplate.postForObject("http://localhost:" + port + "/student", student1, Student.class);

        Faculty facultyOfStudent = this.restTemplate.getForObject("http://localhost:" + port + "/faculty/students-faculty/" + addedStudent.getId(), Faculty.class);

        Assertions
                .assertThat(facultyOfStudent)
                .isEqualTo(testFaculty);
        this.restTemplate.delete("http://localhost:" + port + "/student/" + addedStudent.getId());
        this.restTemplate.delete("http://localhost:" + port + "/faculty/" + testFaculty.getId());

    }



}
