import java.io.*;
import java.util.*;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicInteger;

public class parallel_program
{
	//private static final int numThreads=4;
	private static final int numThreads=2;
	private static final int[] docSizes={1000,5000,10000,15000};
	private static final Random rd=new Random();
	private static final AtomicInteger docIdentifier=new AtomicInteger(1);
	//private static final List<List<String>> threadResults=new ArrayList<>(numThreads);
	
	/*static
	{
		for(int i=0;i<numThreads;i++)
		{
			threadResults.add(new ArrayList<>());
		}
	}*/
	
	public static void main(String[] args)
	{
		long start=System.nanoTime();
		
		File file=new File("long-doc.txt");
		long fileSize=file.length();
		long chunkSize=fileSize/numThreads;
		
		
		ExecutorService executor=Executors.newFixedThreadPool(numThreads);
		CountDownLatch latch=new CountDownLatch(numThreads);
		
		
		for(int i=0;i<numThreads;i++)
		{
			long startOffset=i*chunkSize;
			long endOffset=(i==numThreads-1)?fileSize:(i+1)*chunkSize;
			final int threadIndex=i;
			
			executor.execute(()->{
				processChunk("long-doc.txt",startOffset,endOffset,threadIndex);
				System.out.println("Thread "+threadIndex+" finished execution.");
				latch.countDown();
			});
		}
		
		executor.shutdown();
		
		try
		{
			System.out.println("Waiting for all threads to complete..");
			latch.await();
			System.out.println("All threads completed.");
		}
		catch(InterruptedException e)
		{
			e.printStackTrace();
		}
		
		long end=System.nanoTime();
		long duration=TimeUnit.MILLISECONDS.convert(end-start,TimeUnit.NANOSECONDS);
		System.out.println("Time taken:"+duration+"ms");
		
		
		writeToFile("new-long-doc.txt");
		
		end=System.nanoTime();
		duration=TimeUnit.MILLISECONDS.convert(end-start,TimeUnit.NANOSECONDS);
		System.out.println("Time taken:"+duration+"ms");
	}
	
	
	
	
	/*private static void processChunk(String filePath,long startOffset,long endOffset,int threadIndex)
	{
		try (RandomAccessFile file=new RandomAccessFile(filePath,"r"))
		{
			file.seek(startOffset);
			if(startOffset!=0)
			file.readLine();
			
			
			String line;
			List<String> localList=new ArrayList<>();
			
			int currDocsCount=0,totalLines=0;
			while((line=file.readLine())!=null)
			{
				long currentPosition=file.getFilePointer();
				if(currentPosition>=endOffset) break;
				
				int currentDocId=docIdentifier.incrementAndGet();
				int currDocSize=docSizes[rd.nextInt(docSizes.length)];
				int lineCount=1;
				
				do
				{
					if(file.getFilePointer()>=endOffset) break;
					
					if(line==null)
					break;
					
					localList.add(line+"doc"+currentDocId);
					lineCount++;
					
				}
				while(lineCount<=currDocSize && (line=file.readLine())!=null);
			}
			
			
			threadResults.set(threadIndex,localList);
		}
		catch(IOException e)
		{
			e.printStackTrace();
		}
	}*/
	
	
	
	
	/*private static void writeToFile(String outputFilePath)
	{
		try (BufferedWriter writer=new BufferedWriter(new FileWriter(outputFilePath)))
		{
			for(List<String> threadResult:threadResults)
			{
				for(String line:threadResult)
				{
					writer.write(line);
					writer.newLine();
				}
			}
		}
		catch(IOException e)
		{
			e.printStackTrace();
		}
	}*/
	
	
	
	
	//RandomAccessFile-->Taking too much time(nearly took 5 minutes for program execution using it). Hence using BufferedReader,BufferesWriter
	
	
	private static void processChunk(String filePath,long startOffset,long endOffset,int threadIndex)
	{
		
		try (BufferedReader reader=new BufferedReader(new FileReader(filePath));
		     BufferedWriter writer=new BufferedWriter(new FileWriter("thread_output_"+threadIndex+".txt")))
		{
			String line;
			long bytesRead=0;
			
			while(bytesRead<startOffset && (line=reader.readLine())!=null)
			{
				bytesRead+=line.length()+System.lineSeparator().length();
			}
			
			int currDocsCount=0,totalLines=0;
			while((line=reader.readLine())!=null)
			{
				bytesRead+=line.length()+System.lineSeparator().length();
				if(bytesRead>endOffset) break;
				
				int currentDocId=docIdentifier.incrementAndGet();
				int currDocSize=docSizes[rd.nextInt(docSizes.length)];
				int lineCount=1;
				do
				{
					
					if(line==null)
					break;
					
					writer.write(line+"doc"+currentDocId);
					writer.newLine();
					lineCount++;
					bytesRead+=line.length()+System.lineSeparator().length();
				}
				while(bytesRead<=endOffset && lineCount<=currDocSize && (line=reader.readLine())!=null);
			}
		}
		catch(IOException e)
		{
			e.printStackTrace();
		}
	}
	
	
	
	
	private static void writeToFile(String outputFilePath)
	{
		try (BufferedWriter writer=new BufferedWriter(new FileWriter(outputFilePath)))
		{
			for(int i=0;i<numThreads;i++)
			{
				try(BufferedReader reader=new BufferedReader(new FileReader("thread_output_"+i+".txt")))
				{
					String line;
					while((line=reader.readLine())!=null)
					{
						writer.write(line);
						writer.newLine();
					}
				}
			}
			System.out.println("Merged all thread outputs into "+outputFilePath);
		}
		catch(IOException e)
		{
			e.printStackTrace();
		}
	}
}
