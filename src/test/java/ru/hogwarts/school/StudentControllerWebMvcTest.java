package ru.hogwarts.school;

import org.json.JSONObject;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders;
import ru.hogwarts.school.controller.StudentController;

import ru.hogwarts.school.model.Student;
import ru.hogwarts.school.service.StudentService;

import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(StudentController.class)
public class StudentControllerWebMvcTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private StudentService studentService;

    @Test
    public void getStudentInfoTest() throws Exception {
        Student student = new Student("Bill", "12");
        student.setId(1L);
        when(studentService.findStudent(student.getId())).thenReturn(student);
        mockMvc.perform(MockMvcRequestBuilders
                        .get("/student/" + student.getId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Bill"))
                .andExpect(jsonPath("$.age").value("12"));
    }

    @Test
    public void getStudentInfoNotFoundTest() throws Exception {
        when(studentService.findStudent(1L)).thenReturn(null);

        mockMvc.perform(MockMvcRequestBuilders
                .get("/student/1"))
                .andExpect(status().isNotFound());
    }

    @Test
    public void createStudentTest() throws Exception {
        Student savedStudent = new Student("Bill", "12");
        savedStudent.setId(1L);

        when(studentService.createStudent(any(Student.class))).thenReturn(savedStudent);

        JSONObject studentJson = new JSONObject();
        studentJson.put("name", "Bill");
        studentJson.put("age", "12");

        mockMvc.perform(MockMvcRequestBuilders
                        .post("/student")
                        .content(studentJson.toString())
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Bill"))
                .andExpect(jsonPath("$.age").value("12"))
                .andExpect(jsonPath("$.id").value(1));
    }

    @Test
    public void editStudentTest() throws Exception {
        Student editedStudent = new Student("Tom", "15");
        editedStudent.setId(1L);

        when(studentService.editStudent(any(Student.class), eq(1L))).thenReturn(editedStudent);

        JSONObject studentJson = new JSONObject();
        studentJson.put("name", "Tom");
        studentJson.put("age", "15");

        mockMvc.perform(MockMvcRequestBuilders
                        .put("/student/" + editedStudent.getId())
                        .content(studentJson.toString())
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Tom"))
                .andExpect(jsonPath("$.age").value("15"))
                .andExpect(jsonPath("$.id").value(1));


    }

    @Test
    public void deleteStudentTest() throws Exception {

        mockMvc.perform(MockMvcRequestBuilders
                        .delete("/student/10"))
                .andExpect(status().isOk());
        verify(studentService).deleteStudent(10L);

    }

    @Test
    public void getStudentsByAgeTest() throws Exception {

        Student student1 = new Student("Bill", "12");
        student1.setId(1L);
        Student student2 = new Student("Tom", "12");
        student2.setId(2L);

        when(studentService.getStudentsByAge("12")).thenReturn(List.of(student1, student2));
        mockMvc.perform(MockMvcRequestBuilders
                .get("/student")
                .param("age", "12"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].name").value("Bill"))
                .andExpect(jsonPath("$[1].name").value("Tom"));
    }
    @Test
    public void getStudentInAgeBetweenTest() throws Exception {
        Student student = new Student("Tom", "12");
        student.setId(2L);

        when(studentService.getAllStudentInAgeBetween(11L, 14L)).thenReturn(List.of(student));
        mockMvc.perform(MockMvcRequestBuilders
                .get("/student")
                .param("min", "11")
                .param("max", "14"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].name").value("Tom"));


    }

    @Test
    public void getStudentsOfFacultyTest() throws Exception {

        Student student1 = new Student("Bill", "12");
        student1.setId(1L);
        Student student2 = new Student("Tom", "12");
        student2.setId(2L);

        when(studentService.findStudentsByFacultyId(1L)).thenReturn(List.of(student1, student2));
        mockMvc.perform(MockMvcRequestBuilders
                .get("/student/faculty/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].name").value("Bill"));

    }

}
