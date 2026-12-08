package team5.io;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CompletableFuture;


public class SerializationController {
    FileOutputStream fileOutputStream;
    FileInputStream fileInputStream;

    ObjectOutputStream objectOutputStream;
    ObjectInputStream objectInputStream;

    public String getFilenameWithExtension(UserInterface ui, String extension) {
        return getFilenameWithPrefixAndExtension(ui, "", extension);
    }

    public Object readObjectFromFilename(String pathname){

        try {
            fileInputStream = new FileInputStream(pathname);
            objectInputStream = new ObjectInputStream(fileInputStream);
            Object object = objectInputStream.readObject();
            fileInputStream.close();
            objectInputStream.close();
            return object;
        }
        catch (Exception e) {
            return null;
        }
    }



    public String writeObjectWithFilename(Object object, String fileName, String extension) throws Exception {
        // Strip the extension if the user provided it, so we can inject numbers cleanly
        String baseName = fileName.endsWith(extension) ? fileName.substring(0, fileName.length() - extension.length()) : fileName;

        String outName = baseName + extension;
        
        File file = new File(outName);
        int counter = 1;

        while (file.exists()) {
            // Formats the number as 2 digits (e.g., _01, _02, _10)
            String suffix = String.format("_%02d", counter); 
            outName = baseName + suffix + extension;
            file = new File(outName);
            counter++;
        }

        try (FileOutputStream fileOutputStream = new FileOutputStream(file);
            ObjectOutputStream objectOutputStream = new ObjectOutputStream(fileOutputStream)) {
            
            objectOutputStream.writeObject(object);
        }

        // 4. Return the final name so the calling code knows what it was saved as
        return outName; 
    }

    public String getFilenameWithPrefixAndExtension(UserInterface ui, String prefix, String extension) {
        try {
            File cwd = new File(".");
            File[] files;
            if (prefix == null || prefix.isEmpty()) {
                files = cwd.listFiles((dir, name) -> name.endsWith(extension));
            } else {
                files = cwd.listFiles((dir, name) -> name.startsWith(prefix) && name.endsWith(extension));
            }

            List<String> options = new ArrayList<>();
            if (files != null) {
                for (File f : files) {
                    options.add(f.getName());
                }
            }

            if (options.isEmpty()) {
                String prefixMsg = (prefix == null || prefix.isEmpty()) ? "" : (" with prefix '" + prefix + "'");
                ui.print("No " + extension + " files found in current directory" + prefixMsg);
                    ui.present();
                return null;
            }

            String prompt = "Choose a file to open";
            CompletableFuture<Integer> _handler = ui.getOneChoice(prompt, options);
            ui.present();
            int selection = _handler.join();

            return options.get(selection);
        } catch (Exception e){
            return null;
        }
    }

    
    public ArrayList<Object> getAllObjectsFromFilesWithPrefixAndSuffix(String prefix, String suffix) throws Exception {
        ArrayList<Object> objects = new ArrayList<>();

        File cwd = new File(".");
        File[] files;

        boolean noPrefix = (prefix == null || prefix.isEmpty());
        boolean noSuffix = (suffix == null || suffix.isEmpty());

        if (noPrefix && noSuffix) {
            files = cwd.listFiles();
        } else if (noPrefix) {
            files = cwd.listFiles((dir, name) -> name.endsWith(suffix));
        } else if (noSuffix) {
            files = cwd.listFiles((dir, name) -> name.startsWith(prefix));
        } else {
            files = cwd.listFiles((dir, name) -> name.startsWith(prefix) && name.endsWith(suffix));
        }

        if (files != null) {
            for (File f : files) {
                Object obj = readObjectFromFilename(f.getPath());
                if (obj != null) {
                    objects.add(obj);
                }
            }
        }


        return objects;
    }


}
