// File: Record.java
import java.io.*;

public class Record {
    private int account;
    private String lastName;
    private String firstName;
    private double balance;
    private static final int LENGTH = 15;
    
    public Record() { }
    
    public Record(String firstName, String lastName, int account, double balance)
    {
        StringBuffer buf = new StringBuffer(firstName);
        buf.setLength(LENGTH);
        for (int i = firstName.length(); i < LENGTH; i++)
            buf.setCharAt(i, ' ');
        this.firstName = new String(buf.toString());
        
        buf = new StringBuffer(lastName);
        buf.setLength(LENGTH);
        for (int i = lastName.length(); i < LENGTH; i++)
            buf.setCharAt(i, ' ');
        this.lastName = new String(buf.toString());
        
        this.balance = balance;
        this.account = account;
    }
    
    public void read( RandomAccessFile file ) throws IOException
    {
        account = file.readInt();
        firstName = file.readUTF();
        lastName = file.readUTF();
        balance = file.readDouble();
    }
    
    public void write( RandomAccessFile file ) throws IOException
    {
        file.writeInt(account);
        file.writeUTF(firstName);
        file.writeUTF(lastName);
        file.writeDouble( balance );
    }
    
    public void setAccount( int a ) { account = a; }
    public int getAccount() { return account; }
    
    public void setFirstName( String f ) { firstName = new String(f); }
    public String getFirstName() { return firstName; }
    
    public void setLastName( String l ) { lastName = new String(l); }
    public String getLastName() { return lastName; }
    
    public void setBalance( double b ) { balance = b; }
    public double getBalance() { return balance; }
    
    public String toString() {
        return String.format("%-15s",firstName) + String.format("%-15s",lastName)
            + String.format("%-8d",account) + " " + String.format("$%,10.2f",balance); 
    }
    
    public static int size() { return 46; } 
}