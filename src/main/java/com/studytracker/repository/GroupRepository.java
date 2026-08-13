package com.studytracker.repository;

import com.studytracker.model.Group;

public class GroupRepository extends FileRepository<Group> {

    public GroupRepository(String filePath) {
        super(filePath);
    }

    @Override
    protected String toLine(Group item) {
        return item.getId() + ";" + item.getName();
    }

    @Override
    protected Group fromLine(String line) {
        String[] parts = line.split(";", -1);
        return new Group(Integer.parseInt(parts[0]), parts[1]);
    }

    @Override
    protected int getId(Group item) {
        return item.getId();
    }

    @Override
    protected void setId(Group item, int id) {
        item.setId(id);
    }
}