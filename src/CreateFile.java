// File: CreateFile.java
import java.io.*;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

public class CreateFile {
    private Block block;
    private RandomAccessFile file;
    
    String [] last = {"Dichter","Schmidt","Lara","Williams","Randolph",
                      "Suguri","Thomas", "Dustin", "Glen"};
    String [] first = {"Julius", "Fred", "Ervin", "Ron", "Alvin",
                       "Jangkun","Rogers","Keller","Medina"};
    int [] account = { 1001, 1003, 1005, 1006, 1102, 5556, 1009, 2388, 5575 };
    double [] bal = {1075.35, 755, 23000, 45000, 115560.77, 3005.11, 1000000,
                     12000, 34200 };
    
    public CreateFile() {
        try
        {
            String filename = "rand9.dat";
            Path path = Paths.get("./", filename);
            Files.deleteIfExists(path);
            
            file = new RandomAccessFile( "rand9.dat", "rw" );
            
            long dp = 16L;
            long fp = -1L;
            
            file.writeLong(dp);
            file.writeLong(fp);
            
            for (int i = 0; i < last.length; i++) {
                Record record = new Record(first[i], last[i], account[i], bal[i]);
                
                long prev = -1L;
                long next = -1L;
                
                if (i > 0) {
                    prev = 16L + (i - 1) * Block.size();
                }
                
                if (i < last.length - 1) {
                    next = 16L + (i + 1) * Block.size();
                }
                
                block = new Block(record, prev, next);
                block.write(file);
            }
            
            System.out.println("File created with " + last.length + " blocks");
            System.out.println("Block size: " + Block.size() + " bytes");
            System.out.println("Header at 0-15, First block at 16");
        }
        catch( IOException e )
        {
            System.err.println( "File not opened properly\n" + e.toString() );
            System.exit(1);
        }
        
        try { 
            if (file != null) file.close(); 
        }
        catch (IOException ioe) { }
    }
    
    public static void main( String args[] ) {
        CreateFile accounts = new CreateFile();
        System.out.println("File Created Successfully");
    } 
}