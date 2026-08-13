package com.studytracker.service;

import com.studytracker.model.Group;
import com.studytracker.repository.GroupRepository;
import com.studytracker.repository.StudentRepository;

import java.util.List;

public class GroupService {
    private final GroupRepository groupRepository;
    private final StudentRepository studentRepository;

    public GroupService(GroupRepository groupRepository, StudentRepository studentRepository) {
        this.groupRepository = groupRepository;
        this.studentRepository = studentRepository;
    }

    public List<Group> findAll() {
        return groupRepository.findAll();
    }

    public Group create(String name) {
        validateName(name);
        return groupRepository.add(new Group(0, name));
    }

    public void update(int id, String name) {
        Group group = groupRepository.findById(id)
                .orElseThrow(() -> new ValidationException("Group #" + id + " not found."));
        validateName(name);
        group.setName(name);
        groupRepository.update(group);
    }

    public void delete(int id) {
        boolean hasStudents = studentRepository.findAll().stream().anyMatch(s -> s.getGroupId() == id);
        if (hasStudents) {
            throw new ValidationException("Can't delete the group: there are students here");
        }
        if (!groupRepository.deleteById(id)) {
            throw new ValidationException("Group #" + id + " not found");
        }
    }

    private void validateName(String name) {
        if (name == null || name.isBlank()) {
            throw new ValidationException("The name of the group can't be empty");
        }
        if (name.contains(";")) {
            throw new ValidationException("The name can't have the ';'");
        }
    }
}