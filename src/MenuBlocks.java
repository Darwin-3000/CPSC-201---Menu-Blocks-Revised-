import java.io.*;
import java.util.Scanner;
import javax.swing.JOptionPane;



public class MenuBlocks {

	private Block block;
	private RandomAccessFile file;
	private Scanner kbd = new Scanner(System.in);
	private long dp;
	private long fp;
	
	public MenuBlocks() {
		block = new Block();
		
		try{
			file  = new RandomAccessFile("rand9.dat","rw");
			file.seek(0L);
			
			dp  = file.readLong();
			fp = file.readLong();
			
		}
		catch(IOException e) {
			System.err.println("File not opened propely\n" + e.toString());
			System.exit(1);
		}
	}
	
	public void menu() {
		
		System.out.printf("%n============ BLOCK MENU==============%n");
		System.out.printf("0 - Display All Blocks (Data List)%n");
		System.out.printf("1 - Display Blocks by Last Name%n");
		System.out.printf("2 - Display Blocks By Balance%n");
		System.out.printf("3 - Add new Blocks%n");
		System.out.printf("4 - BLock Structure Dump%n");
		System.out.printf("7 - Display Blocks By Position%n");
		System.out.printf("11 - Quit");
	}
	
	
	
	public void runMenu() {
		do {
			menu();
			System.out.print("\nEnter your choice: ");
			String input  = kbd.nextLine();
			int choice  =Integer.parseInt(input);
			
			switch(choice) {
			case 0: displayAllBlocks(); break;
			case 1: displayBlockByName(); break;
			case 2: displayBlocksByBalance(); break;
			case 3: addBlock(); break;
			
			case 4: blockStructureDump(); break;
			
			case 11: return;
			default: System.out.println("Invalid option"); break;
			
		
	}
	try {Thread.sleep(1500);}
	catch(InterruptedException ie) {}
	
}while(true);
	}
	private void displayBlocksByBalance() {
		// TODO Auto-generated method stub
		 String bal = JOptionPane.showInputDialog("Enter Maximum Balance:");
	        if(bal == null) return;
	        double balance = Double.parseDouble(bal);
	        
	        System.out.println("\n═══════════ BLOCKS WITH BALANCE < " + balance + " ═══════════");
	        System.out.printf("%-10s %-15s %-15s %-9s %-10s%n","Block#","First","Last","Account","Balance");
	        System.out.printf("%-10s %-15s %-15s %-9s %-10s%n","------","-----","----","-------","-------");
	        
	        try {
	            long current = dp;
	            int count = 0;
	            
	            while (current != -1L) {
	                file.seek(current);
	                block.read(file);
	                
	                Record rec = block.getRecord();
	                if (!rec.getFirstName().contains("VOID") && rec.getBalance() < balance) {
	                    System.out.printf("%-10d ", current);
	                    System.out.println(rec);
	                    count++;
	                }
	                
	                current = block.getNext();
	            }
	            
	            System.out.println(count + " block(s) displayed");
	        }
	        catch(IOException ioe) {
	            System.err.println("Error displaying blocks: " + ioe);
	        }
	}

	private void displayBlockByName() {
		// TODO Auto-generated method stub
		 String name = JOptionPane.showInputDialog("Enter last name to find:");
	        if(name == null || name.trim().isEmpty()) return;
	        
	        System.out.println("\n═══════════ SEARCHING BLOCKS ═══════════");
	        System.out.printf("%-10s %-15s %-15s %-9s %-10s%n","Block#","First","Last","Account","Balance");
	        System.out.printf("%-10s %-15s %-15s %-9s %-10s%n","------","-----","----","-------","-------");
	        
	        try {
	            long current = dp;
	            int count = 0;
	            
	            while (current != -1L) {
	                file.seek(current);
	                block.read(file);
	                
	                Record rec = block.getRecord();
	                if (rec.getLastName().toLowerCase().contains(name.toLowerCase())
	                    && !rec.getFirstName().contains("VOID")) {
	                    System.out.printf("%-10d ", current);
	                    System.out.println(rec);
	                    count++;
	                }
	                
	                current = block.getNext();
	            }
	            
	            if (count > 0)
	                System.out.println("Found " + count + " block(s) matching \"" + name + "\"");
	            else
	                System.out.println("No blocks found matching \"" + name + "\"");
	        }
	        catch(IOException ioe) {
	            System.err.println("Error searching: " + ioe);
	        }
		
	}

	public void add(Record newRecord) {
		
		try {
			long newBlockLocation;
			
			if(fp != -1L)
			{
				newBlockLocation  = fp;
				file.seek(fp);
				block.read(file);
				fp = block.getNext();
				updateHeader();
				System.out.println("->Reusing free block at position: " + newBlockLocation);
				
			}else {
				newBlockLocation  = file.length();
				System.out.println(" Creating new block at position " + newBlockLocation);
				
			}
			if(dp  == -1L) {
				Block newBlock = new Block(newRecord,-1l,-1L);
				file.seek(newBlockLocation);
				newBlock.write(file);
				dp = newBlockLocation;
				updateHeader();
				System.out.println("Added as first Block in data list ");
				
			}else {
				long current   = dp;
				long lastBlock  = -1L;
				while(current != -1L) {
					lastBlock = current;
					file.seek(current);
					block.read(file);
					current = block.getNext();//move along the next block in terms of next pointer
				}
				
				Block newBlock  = new Block(newRecord,lastBlock, -1L);
				file.seek(newBlockLocation);;
				newBlock.write(file);
				
				file.seek(lastBlock);
				block.read(file);
				block.setNext(newBlockLocation);
				file.seek(lastBlock);
				block.write(file);
				System.out.println("Linked to prevois block at position : " + lastBlock );
				
			}
			System.out.println("Block successfully adde to end of data list ");
			
		}
		catch(IOException ioe) {
			System.err.println("Error adding block: "+ ioe);
		}
	}
	public void addBlock() {
		String last = JOptionPane.showInputDialog("Enter last name");
		if(last == null) return;
		String first = JOptionPane.showInputDialog("Enter first name");
		
		if(first == null)return;
		int account = Integer.parseInt(JOptionPane.showInputDialog("Enter account number"));
		double balance = Double.parseDouble(JOptionPane.showInputDialog("Enter balance amount"));
		
		Record newRecord = new Record(first,last,account,balance);
		System.out.println("\n Adding new Block");
		add(newRecord);
	}
		public void displayAllBlocks() {
			System.out.println("\n========= DATA BLOCKS==============");
			System.out.printf("%-10s %-15s %-15s %-9s %-10s%n","Blocks","First","Last","Account","Balance");
			System.out.printf("%-10s%-15s%-15s%-9s%-10s%n","-----","-----","----","-------","-------");
			try {
				long current  = dp;
				int count  = 0;
				while (current !=-1L) {
					file.seek(current);;
					block.read(file);
					
					Record rec =block.getRecord();
					if(!rec.getFirstName().contains("VOID")) {
						System.out.printf("%-10s", current);
						System.out.println(rec);
						count++;
					}
					current= block.getNext();
				}
				System.out.println("==================================");
				System.out.println("Total active blocks" + count);
			}
			catch (IOException ioe) {
				System.err.println("Error displ;aying blocks" +ioe);
			}
		}
		
		public void blockStructureDump() {
			System.out.println("\n================ BLOCK STRUCTURE DUMP=============");
			System.out.println("Header: DP = " +dp + " ,FP" + fp);
			System.out.printf("%-10s %-8s%-8s%-15s%-15s%n", "Position","PREV","NEXT","First","Last");
			System.out.printf("%-10s %-8s %-8s%-15s%-15s%n", "-------","----","----","-----","----");
			
			try {
				long current  = dp;
				int count  = 0;
				
				while(current != -1L) {
					file.seek(current);
					block.read(file);
					Record rec = block.getRecord();
					System.out.printf("%-10d%-8s%-8s%-15s%-15s%n", 
							current,(block.getPrev() == -1L ? "NULL": String.valueOf(block.getPrev())),
							(block.getNext() == -1L ?"NULL" :String.valueOf(block.getNext())),
							
							rec.getFirstName().trim(),
							rec.getLastName());
					
					
					count++;
					current = block.getNext();
					}
				System.out.println("\n Total Blocks in Structure: " + count );
					
					
				}catch(IOException ioe) {
					System.err.println("Error dumping blocks strucure" + ioe);
			}
		
		}
		
		private void updateHeader() throws IOException{
			file.seek(0L);
			file.writeLong(dp);
			file.writeLong(fp);//reseting the dummy block 
		}
		
		public static void main(String[] args) {
	        MenuBlocks menuProg = new MenuBlocks();
	        menuProg.runMenu();
	        System.out.println("\n✓ Block Management Program Completed");
	    }
		
	}
		
		
		
		
		

	
