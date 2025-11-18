package efapp.service;

import efapp.model.StudentProfile;

import java.io.*;
import java.util.ArrayList;
import java.util.List;

public class DataStore {
    private final String fileName;

    public DataStore(String fileName) {
        this.fileName = fileName;
    }

    @SuppressWarnings("unchecked")
    public List<StudentProfile> loadAllStudents() {
        File f = new File(fileName);
        if (!f.exists()) {
            return new ArrayList<>();
        }
        try (ObjectInputStream in = new ObjectInputStream(new FileInputStream(f))) {
            Object obj = in.readObject();
            if (obj instanceof List<?> list) {
                return (List<StudentProfile>) list;
            }
        } catch (IOException | ClassNotFoundException e) {
            e.printStackTrace();
        }
        return new ArrayList<>();
    }

    public void saveAllStudents(List<StudentProfile> students) {
        try (ObjectOutputStream out = new ObjectOutputStream(new FileOutputStream(fileName))) {
            out.writeObject(students);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}
