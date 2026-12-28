package ru.hogwarts.school;

import org.json.JSONObject;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders;
import ru.hogwarts.school.controller.FacultyController;
import ru.hogwarts.school.model.Faculty;
import ru.hogwarts.school.service.FacultyService;

import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;


@WebMvcTest(FacultyController.class)
public class FacultyControllerWebMvcTest {
    @Autowired
    private MockMvc mockMvc;
    @MockitoBean
    private FacultyService facultyService;
    @Test
    public void getFacultyInfoTest() throws Exception {
        Faculty faculty = new Faculty(1L, "Gryffindor", "Red");
        when(facultyService.findFaculty(1L)).thenReturn(faculty);
        mockMvc.perform(MockMvcRequestBuilders
                .get("/faculty/" + faculty.getId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Gryffindor"))
                .andExpect(jsonPath("$.color").value("Red"));
    }

    @Test
    public void createFacultyTest() throws Exception {
        Faculty createdFaculty = new Faculty(1L, "Gryffindor", "Red");
        when(facultyService.createFaculty(any(Faculty.class))).thenReturn(createdFaculty);
        JSONObject facultyJson = new JSONObject();
        facultyJson.put("name", "Gryffindor");
        facultyJson.put("color", "Red");

        mockMvc.perform(MockMvcRequestBuilders
                .post("/faculty")
                .content(facultyJson.toString())
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Gryffindor"))
                .andExpect(jsonPath("$.color").value("Red"))
                .andExpect(jsonPath("$.id").value(1L));

    }

    @Test
    public void editFacultyTest() throws Exception{
        Faculty editedFaculty = new Faculty(1L, "Gryffindor", "Red");
        when(facultyService.editFaculty(eq(1L),any(Faculty.class))).thenReturn(editedFaculty);
        JSONObject facultyJson = new JSONObject();
        facultyJson.put("name", "Gryffindor");
        facultyJson.put("color", "Red");
        mockMvc.perform(MockMvcRequestBuilders
                .put("/faculty/" + editedFaculty.getId())
                .content(facultyJson.toString())
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Gryffindor"))
                .andExpect(jsonPath("$.color").value("Red"))
                .andExpect(jsonPath("$.id").value(1));
    }

    @Test
    public void deleteFacultyTest() throws Exception {
        mockMvc.perform(MockMvcRequestBuilders
                .delete("/faculty/5"))
                .andExpect(status().isOk());
        verify(facultyService).deleteFaculty(5L);
    }

    @Test
    public void getFacultyByColorTest() throws Exception {
        Faculty faculty1 = new Faculty(1L, "Gryffindor", "Red");
        Faculty faculty2 = new Faculty(2L, "Slytherin", "Red");
        when(facultyService.getFacultyByColor("Red")).thenReturn(List.of(faculty1, faculty2));
        mockMvc.perform(MockMvcRequestBuilders
                .get("/faculty")
                .param("color", "Red"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].name").value("Gryffindor"))
                .andExpect(jsonPath("$[1].name").value("Slytherin"));


    }

    @Test
    public void getFacultyByNameTest() throws Exception {
        Faculty faculty = new Faculty(2L, "Slytherin", "Golden");
        when(facultyService.getFacultyByName("Slytherin")).thenReturn(List.of(faculty));
        mockMvc.perform(MockMvcRequestBuilders
                        .get("/faculty")
                        .param("name", "Slytherin"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].name").value("Slytherin"));
    }

    @Test
    public void getStudentsFacultyTest() throws Exception {
        Faculty faculty1 = new Faculty(1L, "Gryffindor", "Red");

        when(facultyService.getStudentsFaculty(1L)).thenReturn(faculty1);
        mockMvc.perform(MockMvcRequestBuilders
                .get("/faculty/students-faculty/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Gryffindor"))
                .andExpect(jsonPath("$.color").value("Red"));
    }

}
