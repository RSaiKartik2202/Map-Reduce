import java.io.*;
import java.util.*;
import java.util.concurrent.TimeUnit;

public class sequential_program
{
    public static void main(String[] args)
    {
        long start=System.nanoTime();
        BufferedReader fileInput;
        
        try
        {
            fileInput=new BufferedReader(new FileReader("long-doc.txt"));
        }
        catch(FileNotFoundException e)
        {
            System.err.println("Error opening file");
            return;
        }
        
        String line;
        int[] docSizes={1000,5000,10000,15000};
        
        //uniform distribution
        Random rd=new Random();
        List<String> newText =new ArrayList<>();
        String docIdentifier="doc";
        int currDocsCount=0,totalLines=0;
        
        // modifying text
        try
        {
            while((line=fileInput.readLine())!=null)
            {
                currDocsCount++;
                int randomIndex=rd.nextInt(4);
                int currDocSize=docSizes[randomIndex];
                int lineCount=1;
                do
                {
                    totalLines++;
                    line=line+docIdentifier+currDocsCount;
                    newText.add(line);
                    lineCount++;
                }while(lineCount<=currDocSize && (line=fileInput.readLine())!=null);
            }
        }
        catch(IOException e)
        {
            e.printStackTrace();
        }
        finally
        {
            try
            {
                fileInput.close();
            }
            catch(IOException e)
            {
                e.printStackTrace();
            }
        }
        
        System.out.println("Total number of lines in text file: "+totalLines);
        System.out.println("Number of Unique doc Ids: "+currDocsCount);
        
        // writing back the modified text to the text file
        BufferedWriter fileOutput;
        try
        {
            fileOutput=new BufferedWriter(new FileWriter("new-long-doc.txt"));
            for(String it : newText)
            {
                fileOutput.write(it);
                fileOutput.newLine();
            }
            fileOutput.close();
        }
        catch(IOException e)
        {
            System.err.println("Error opening file");
            return;
        }
        
        long end=System.nanoTime();
        long duration=TimeUnit.MILLISECONDS.convert(end-start,TimeUnit.NANOSECONDS);
        System.out.println("Time taken to execute: "+duration+"ms");
    }
}


