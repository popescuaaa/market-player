package planner;
import java.io.FileWriter;
import java.io.IOException;
import java.util.Objects;


public class Writer {
    private String fileRef;
    private String name;

    public Writer(String name) {
        this.name = name;
    }

    public String getFileRef() {
        return fileRef;
    }

    public void setFileRef(String newFileRef) {
        this.fileRef = newFileRef;
    }

    public void write(String text) throws Exception {
        if (Objects.equals(this.fileRef, "")) {
            throw new Exception("The fileRef should be set");
        }

        try {
            FileWriter writer = new FileWriter(fileRef);
            writer.write(text);
            writer.close();  // must close manually
            System.out.println(this.name + ": Successfully wrote to the file.");
        } catch (IOException e) {
            System.out.println("An error occurred.");
            e.printStackTrace();
        }
    }
}
