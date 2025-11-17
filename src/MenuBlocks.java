//File: MenuBlocks.java
import java.io.*;
import java.util.Scanner;
import javax.swing.JOptionPane;

public class MenuBlocks {
    private Block block;
    private RandomAccessFile file;
    private Scanner kbd = new Scanner(System.in);
    private long dp; // Data pointer
    private long fp; // Free pointer
    
    public MenuBlocks() {
        block = new Block();
        try {
            file = new RandomAccessFile("rand9.dat", "rw");
            file.seek(0L);
            dp = file.readLong();
            fp = file.readLong();
        }
        catch(IOException e) {
            System.err.println("File not opened properly\n" + e.toString());
            System.exit(1);
        }
    }
    
    public void menu() {
        System.out.printf("%n============ BLOCK MENU ==============%n");
        System.out.printf("0 - Display All Blocks (Data List)%n");
        System.out.printf("1 - Display Blocks by Last Name%n");
        System.out.printf("2 - Display Blocks By Balance%n");
        System.out.printf("3 - Add New Block%n");
        System.out.printf("4 - Delete Block%n");
        System.out.printf("5 - Block Structure Dump%n");
        System.out.printf("6 - Quit%n");
        System.out.printf("======================================%n");
    }
    
    public void runMenu() {
        do {
            menu();
            System.out.print("Enter your choice: ");
            String input = kbd.nextLine();
            int choice = Integer.parseInt(input);
            System.out.printf("%n");
            
            switch (choice) {
                case 0: displayAllBlocks(); break;
                case 1: displayBlockByName(); break;
                case 2: displayBlocksByBalance(); break;
                case 3: addBlock(); break;
                case 4: deleteBlock(); break;
                case 5: blockStructureDump(); break;
                case 6: return;
                default: System.out.println("Invalid option"); break;
            }
            
            try { Thread.sleep(1000); }
            catch(InterruptedException ie) {}
        } while(true);
    }
    
    // Blockified add - maintains sequential order in linked list
    public void add(Record newRecord) {
        try {
            long newBlockLocation;
            
            System.out.println("→ Adding new block...");
            
            // Check free list first
            if (fp != -1L) {
                // Reuse free block
                newBlockLocation = fp;
                file.seek(fp);
                Block freeBlock = new Block();
                freeBlock.read(file);
                
                // Update fp to next free block
                long nextFree = freeBlock.getNext();
                fp = nextFree;
                updateHeader();
                
                System.out.println("→ Reusing free block at position: " + newBlockLocation);
                
                // Insert block back in sequential position in linked list
                insertBlockInOrder(newBlockLocation, newRecord);
                
            } else {
                // No free blocks, create at end of file
                newBlockLocation = file.length();
                System.out.println("→ Creating new block at position: " + newBlockLocation);
                
                // Add to end of linked list
                addToEndOfList(newBlockLocation, newRecord);
            }
            
            System.out.println("✓ Block successfully added");
        }
        catch(IOException ioe) {
            System.err.println("Error adding block: " + ioe);
        }
    }
    
    // Insert a block in its proper sequential position in the linked list
    private void insertBlockInOrder(long newBlockLocation, Record newRecord) throws IOException {
        if (dp == -1L) {
            // Empty list - this becomes first block
            Block newBlock = new Block(newRecord, -1L, -1L);
            file.seek(newBlockLocation);
            newBlock.write(file);
            dp = newBlockLocation;
            updateHeader();
            System.out.println("→ Added as FIRST block (HEAD)");
            return;
        }
        
        // Find where this block should go in sequential order
        long current = dp;
        long prevBlock = -1L;
        
        while (current != -1L && current < newBlockLocation) {
            prevBlock = current;
            file.seek(current);
            block.read(file);
            current = block.getNext();
        }
        
        // Now insert between prevBlock and current
        if (prevBlock == -1L) {
            // Insert at beginning (new block becomes head)
            Block newBlock = new Block(newRecord, -1L, dp);
            file.seek(newBlockLocation);
            newBlock.write(file);
            
            // Update old head's prev pointer
            file.seek(dp);
            block.read(file);
            block.setPrev(newBlockLocation);
            file.seek(dp);
            block.write(file);
            
            dp = newBlockLocation;
            updateHeader();
            System.out.println("→ Inserted at HEAD");
        } else {
            // Insert in middle or end
            Block newBlock = new Block(newRecord, prevBlock, current);
            file.seek(newBlockLocation);
            newBlock.write(file);
            
            // Update previous block's next pointer
            file.seek(prevBlock);
            block.read(file);
            block.setNext(newBlockLocation);
            file.seek(prevBlock);
            block.write(file);
            
            // Update next block's prev pointer (if exists)
            if (current != -1L) {
                file.seek(current);
                block.read(file);
                block.setPrev(newBlockLocation);
                file.seek(current);
                block.write(file);
                System.out.println("→ Inserted between blocks " + prevBlock + " and " + current);
            } else {
                System.out.println("→ Inserted at END after block " + prevBlock);
            }
        }
    }
    
    // Add a new block to the end of the linked list
    private void addToEndOfList(long newBlockLocation, Record newRecord) throws IOException {
        if (dp == -1L) {
            // Empty list - this becomes first block
            Block newBlock = new Block(newRecord, -1L, -1L);
            file.seek(newBlockLocation);
            newBlock.write(file);
            dp = newBlockLocation;
            updateHeader();
            System.out.println("→ Added as FIRST block (HEAD)");
        } else {
            // Find last block
            long current = dp;
            long lastBlock = -1L;
            
            while (current != -1L) {
                lastBlock = current;
                file.seek(current);
                block.read(file);
                current = block.getNext();
            }
            
            // Create new block at end
            Block newBlock = new Block(newRecord, lastBlock, -1L);
            file.seek(newBlockLocation);
            newBlock.write(file);
            
            // Update old last block's next pointer
            file.seek(lastBlock);
            block.read(file);
            block.setNext(newBlockLocation);
            file.seek(lastBlock);
            block.write(file);
            
            System.out.println("→ Added to END after block " + lastBlock);
        }
    }
    
    // Blockified search
    public long search(String lastName) {
        try {
            long current = dp;
            int position = 0;
            
            while (current != -1L) {
                file.seek(current);
                block.read(file);
                Record rec = block.getRecord();
                
                if (rec.getLastName().trim().equalsIgnoreCase(lastName.trim()) 
                    && !rec.getFirstName().contains("VOID")) {
                    System.out.println("→ Found at block position: " + current + " (index " + position + ")");
                    return current;
                }
                
                current = block.getNext();
                position++;
            }
            
            return -1L;
        }
        catch(IOException ioe) {
            System.err.println("Error searching: " + ioe);
            return -1L;
        }
    }
    
    public void displayAllBlocks() {
        System.out.println("\n========= DATA BLOCKS ==============");
        System.out.printf("%-10s %-15s %-15s %-9s %-10s%n","Block#","First","Last","Account","Balance");
        System.out.printf("%-10s %-15s %-15s %-9s %-10s%n","------","-----","----","-------","-------");
        
        try {
            // Display by file position order (not linked list order)
            long position = 16L; // First block position
            int count = 0;
            
            while (position < file.length()) {
                file.seek(position);
                block.read(file);
                
                Record rec = block.getRecord();
                if (!rec.getFirstName().contains("VOID")) {
                    System.out.printf("%-10d ", position);
                    System.out.println(rec);
                    count++;
                }
                
                position += Block.size(); // Move to next block position
            }
            
            System.out.println("==================================");
            System.out.println("Total active blocks: " + count);
        }
        catch(IOException ioe) {
            System.err.println("Error displaying blocks: " + ioe);
        }
    }
    
    public void displayBlockByName() {
        String name = JOptionPane.showInputDialog("Enter last name to find:");
        if(name == null || name.trim().isEmpty()) return;
        
        System.out.println("\n========= SEARCHING BLOCKS ==============");
        System.out.printf("%-10s %-15s %-15s %-9s %-10s%n","Block#","First","Last","Account","Balance");
        System.out.printf("%-10s %-15s %-15s %-9s %-10s%n","------","-----","----","-------","-------");
        
        try {
            // Search by file position order
            long position = 16L;
            int count = 0;
            
            while (position < file.length()) {
                file.seek(position);
                block.read(file);
                
                Record rec = block.getRecord();
                if (rec.getLastName().toLowerCase().contains(name.toLowerCase())
                    && !rec.getFirstName().contains("VOID")) {
                    System.out.printf("%-10d ", position);
                    System.out.println(rec);
                    count++;
                }
                
                position += Block.size();
            }
            
            if (count > 0)
                System.out.println("Found " + count + " block(s)");
            else
                System.out.println("No blocks found");
        }
        catch(IOException ioe) {
            System.err.println("Error searching: " + ioe);
        }
    }
    
    public void displayBlocksByBalance() {
        String bal = JOptionPane.showInputDialog("Enter Maximum Balance:");
        if(bal == null) return;
        double balance = Double.parseDouble(bal);
        
        System.out.println("\n========= BLOCKS WITH BALANCE < " + balance + " ==============");
        System.out.printf("%-10s %-15s %-15s %-9s %-10s%n","Block#","First","Last","Account","Balance");
        System.out.printf("%-10s %-15s %-15s %-9s %-10s%n","------","-----","----","-------","-------");
        
        try {
            // Display by file position order
            long position = 16L;
            int count = 0;
            
            while (position < file.length()) {
                file.seek(position);
                block.read(file);
                
                Record rec = block.getRecord();
                if (!rec.getFirstName().contains("VOID") && rec.getBalance() < balance) {
                    System.out.printf("%-10d ", position);
                    System.out.println(rec);
                    count++;
                }
                
                position += Block.size();
            }
            
            System.out.println(count + " block(s) displayed");
        }
        catch(IOException ioe) {
            System.err.println("Error displaying blocks: " + ioe);
        }
    }
    
    public void blockStructureDump() {
        System.out.println("\n================ BLOCK STRUCTURE DUMP =============");
        System.out.println("Header: DP = " + dp + ", FP = " + fp);
        System.out.println();
        System.out.printf("%-10s %-8s %-8s %-15s %-15s%n","Position","PREV","NEXT","First","Last");
        System.out.printf("%-10s %-8s %-8s %-15s %-15s%n","--------","----","----","-----","----");
        
        try {
            // Display by file position order (not linked list order)
            long position = 16L;
            int count = 0;
            
            while (position < file.length()) {
                file.seek(position);
                block.read(file);
                Record rec = block.getRecord();
                
                System.out.printf("%-10d %-8s %-8s %-15s %-15s%n",
                    position,
                    (block.getPrev() == -1L ? "NULL" : String.valueOf(block.getPrev())),
                    (block.getNext() == -1L ? "NULL" : String.valueOf(block.getNext())),
                    rec.getFirstName().trim(),
                    rec.getLastName().trim());
                
                count++;
                position += Block.size();
            }
            
            System.out.println("\nTotal blocks in structure: " + count);
        }
        catch(IOException ioe) {
            System.err.println("Error dumping structure: " + ioe);
        }
    }
    
    public void addBlock() {
        String last = JOptionPane.showInputDialog("Enter Last Name:");
        if(last == null) return;
        String first = JOptionPane.showInputDialog("Enter First Name:");
        if(first == null) return;
        String acctStr = JOptionPane.showInputDialog("Enter Account Number:");
        int account = Integer.parseInt(acctStr);
        String balStr = JOptionPane.showInputDialog("Enter Balance:");
        double balance = Double.parseDouble(balStr);
        
        Record newRecord = new Record(first, last, account, balance);
        add(newRecord);
    }
    
    public void deleteBlock() {
        String name = JOptionPane.showInputDialog("Enter Last Name to Delete:");
        if(name == null || name.trim().isEmpty()) return;
        
        System.out.println("→ Searching for block to delete...");
        
        try {
            long foundPosition = search(name);
            
            if (foundPosition == -1L) {
                System.out.println("✗ No block found");
                return;
            }
            
            file.seek(foundPosition);
            block.read(file);
            
            System.out.println("→ Deleting block at position: " + foundPosition);
            
            long nextBlock = block.getNext();
            long prevBlock = block.getPrev();
            
            System.out.println("→ Unlinking: PREV = " + prevBlock + ", NEXT = " + nextBlock);
            
            // Unlink from data list
            if (prevBlock != -1L) {
                file.seek(prevBlock);
                Block prevB = new Block();
                prevB.read(file);
                prevB.setNext(nextBlock);
                file.seek(prevBlock);
                prevB.write(file);
            } else {
                // Deleting first block
                dp = nextBlock;
                updateHeader();
            }
            
            if (nextBlock != -1L) {
                file.seek(nextBlock);
                Block nextB = new Block();
                nextB.read(file);
                nextB.setPrev(prevBlock);
                file.seek(nextBlock);
                nextB.write(file);
            }
            
            // Mark as VOID
            Record rec = block.getRecord();
            StringBuffer buf = new StringBuffer("VOID");
            buf.setLength(15);
            for (int i = 4; i < 15; i++)
                buf.setCharAt(i, ' ');
            rec.setFirstName(buf.toString());
            
            // Add to free list
            block.setNext(fp);
            block.setPrev(-1L);
            file.seek(foundPosition);
            block.write(file);
            
            fp = foundPosition;
            updateHeader();
            
            System.out.println("→ Moved block to free list");
            System.out.println("✓ Block deleted successfully");
        }
        catch(IOException ioe) {
            System.err.println("Error deleting block: " + ioe);
        }
    }
    
    private void updateHeader() throws IOException {
        file.seek(0L);
        file.writeLong(dp);
        file.writeLong(fp);
    }
    
    public static void main(String[] args) {
        MenuBlocks menuProg = new MenuBlocks();
        menuProg.runMenu();
        System.out.println("\n✓ Block Management Program Completed");
    }
}