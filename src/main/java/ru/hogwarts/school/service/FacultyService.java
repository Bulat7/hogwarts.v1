package ru.hogwarts.school.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import ru.hogwarts.school.model.Faculty;
import ru.hogwarts.school.repository.FacultyRepository;

import java.util.*;

@Service
public class FacultyService {

    private static final Logger logger = LoggerFactory.getLogger(FacultyService.class);

    private final FacultyRepository facultyRepository;

    @Autowired
    public FacultyService(FacultyRepository facultyRepository) {
        this.facultyRepository = facultyRepository;
    }

    public Faculty createFaculty (Faculty faculty) {
        logger.info("Was invoked method for create faculty");
        return facultyRepository.save(faculty);
    }

    public Faculty findFaculty (Long id) {
        logger.info("Was invoked method for find faculty");
        return facultyRepository.findById(id).orElse(null);
    }

    public Faculty editFaculty(Long id, Faculty faculty) {
        logger.info("Was invoked method for edit faculty");
        //Самый странный метод из присутствующих, сначала он проверяет
        //существует ли действительно искомый факультет в базе данных, хорошо есть
        //необходимый метод existById, затем он прописывает в объект id что бы
        //JPA поняла какой нужен и вот его перезаписала.
        //Обусловлено это механикой save - которая сама определяет создать новую
        // или перезаписать старую запись (insert - update).

        if(faculty.getId() == null || !facultyRepository.existsById(id)) {
            logger.warn("Faculty with id - {} dont found", id);
            return null;
        }
        faculty.setId(id);
        return facultyRepository.save(faculty);
    }

    public void deleteFaculty(Long id) {
        logger.info("Was invoked method for delete faculty");
        facultyRepository.deleteById(id);
    }

    public Collection<Faculty> getFacultyByColor(String searchedColor) {
        logger.info("Was invoked method for search faculty by color");
        return facultyRepository.findByColor(searchedColor);
    }

    public Collection<Faculty> getFacultyByName(String searchedFacultyName) {
        logger.info("Was invoked method for search faculty by name");
        return facultyRepository.findByName(searchedFacultyName);
    }

    public Faculty getStudentsFaculty(Long studentsId) {
        logger.info("Was invoked method for search students faculty");
        return facultyRepository.findByStudents_Id(studentsId);

    }
}
