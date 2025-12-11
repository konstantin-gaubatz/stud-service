package ait.cohort70.student.service;

import ait.cohort70.student.dao.StudentRepository;
import ait.cohort70.student.dto.ScoreDto;
import ait.cohort70.student.dto.StudentCredentialsDto;
import ait.cohort70.student.dto.StudentDto;
import ait.cohort70.student.dto.StudentUpdateDto;
import ait.cohort70.student.dto.exceptions.EntityExistException;
import ait.cohort70.student.dto.exceptions.NotFoundException;
import ait.cohort70.student.model.Student;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class StudentServiceImpl implements StudentService {

    private final StudentRepository studentRepository;

    @Override
    public void addStudent(StudentCredentialsDto studentCredentialsDto) {
        if (studentRepository.findById(studentCredentialsDto.getId()).isEmpty()) {
            Student student = new Student(studentCredentialsDto.getId(), studentCredentialsDto.getName(),
                    studentCredentialsDto.getPassword());
            studentRepository.save(student);
        } else {
            throw new EntityExistException();
        }
    }

    @Override
    public StudentDto findStudent(Long id) {
        Student student = studentRepository.findById(id).orElseThrow(NotFoundException::new);
        return new StudentDto(student.getId(), student.getName(), student.getScores());
    }

    @Override
    public StudentDto removeStudent(Long id) {
        Student student = studentRepository.findById(id).orElseThrow(NotFoundException::new);
        studentRepository.deleteById(id);
        return new StudentDto(student.getId(), student.getName(), student.getScores());
    }

    @Override
    public StudentCredentialsDto updateStudent(Long id, StudentUpdateDto studentUpdateDto) {
        Student student = studentRepository.findById(id).orElseThrow(NotFoundException::new);
        student.setPassword(studentUpdateDto.getPassword());
        studentRepository.save(student);
        return new StudentCredentialsDto(student.getId(), student.getName(), student.getPassword());
    }

    @Override
    public void addScore(Long id, ScoreDto scoreDto) {
        Student student = studentRepository.findById(id).orElseThrow(NotFoundException::new);
        student.addScore(scoreDto.getExamName(), scoreDto.getScore());
    }

    @Override
    public List<StudentDto> findStudentsByName(String name) {
        List<Student> allStudents = studentRepository.findAll();
        List<Student> filtered = allStudents.stream()
                .filter(student -> student.getName().equalsIgnoreCase(name))
                .toList();
        List<StudentDto> result = filtered.stream()
                .map(student -> new StudentDto(student.getId(), student.getName(), student.getScores()))
                .toList();
        return result;
    }

    @Override
    public Long countStudentsByNames(Set<String> names) {
        Long counter = 0L;
        for (String name : names) {
            List<StudentDto> studentsByOneName = findStudentsByName(name);
            counter += studentsByOneName.size();
        }

        if (counter == 0) {
            throw  new NotFoundException();
        }
        return counter;
    }

    @Override
    public List<StudentDto> findStudentsByExamNameMinScore(String examName, Integer minScore) {
        List<Student> allStudents = studentRepository.findAll();
        List<Student> filtered = allStudents.stream()
                .filter(student -> {
                    Integer someScore = student.getScores().get(examName);
                    return someScore != null && someScore >= minScore;
                })
                .toList();
        List<StudentDto> result = filtered.stream()
                .map(student -> new StudentDto(student.getId(), student.getName(), student.getScores()))
                .toList();

        if (result.isEmpty()) {
            throw new NotFoundException();
        }
        return result;
    }
}
