package utils;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;

/**
 *
 */

public class NetworkShare
{
	private static NetworkShare instance = null;
	private String url = "";
	private String username = "";
	private String password = "";
	
	private NetworkShare(String url, String username, String password)
	{
		this.url = url;
		this.username = username;
		this.password = password;
	}
	
	public static NetworkShare getInstance(String url, String username, String password)
	{
		if (instance == null)
			instance = new NetworkShare(url, username, password);
		
		return instance;
	}
	
	public static NetworkShare getInstanceData()
	{
		return instance;
	}
	
	public boolean openConnection()
	{
		try{
			boolean out = false;
			String conn_string = "net use " + url + " " + password + " /USER:" + username;
			System.out.println("conn string: " + conn_string);
			ProcessBuilder pb = new ProcessBuilder("cmd.exe", "/c", conn_string);
			Process p = pb.start();
			InputStream is = p.getInputStream();
			BufferedReader br = new BufferedReader(new InputStreamReader(is));
			String line = null;
			
			while ((line = br.readLine()) != null)
				if (line.contains("Esecuzione comando riuscita"))
					out = true;
			
			try
			{
				p.waitFor();
			}
			catch (InterruptedException ex)
			{
				ex.printStackTrace();
			}
			System.out.println(out);
			
			out = isConnectionOpen();
			
			return out;
		}
		catch(IOException e){
			return false;
		}
	}
	
	public boolean closeConnection()
	{
		try{
			boolean out = false;
			String conn_string = "net use " + url + " /DELETE /Y";
			ProcessBuilder pb = new ProcessBuilder("cmd.exe", "/c", conn_string);
			Process p = pb.start();
			InputStream is = p.getInputStream();
			BufferedReader br = new BufferedReader(new InputStreamReader(is));
			String line = null;
			
			while ((line = br.readLine()) != null)
				if (line.contains("Eliminazione") && line.contains("riuscita"))
					out = true;
			try
			{
				p.waitFor();
			}
			catch (InterruptedException ex)
			{
				ex.printStackTrace();
			}
			
			return out;
		}
		catch(IOException e){
			return false;
		}
	}
	
	
	
	public boolean isConnectionOpen()
	{
		try
		{
			boolean out = false;
			String conn_string = "net use";
			ProcessBuilder pb = new ProcessBuilder("cmd.exe", "/c", conn_string);
			Process p = pb.start();
			InputStream is = p.getInputStream();
			BufferedReader br = new BufferedReader(new InputStreamReader(is));
			String line = null;
			
			while ((line = br.readLine()) != null)
				if (line.contains(url))
					if (line.startsWith("OK"))
						out = true;
			
			try
			{
				p.waitFor();
			}
			catch (InterruptedException ex)
			{
				ex.printStackTrace();
			}
			
			return out;
		}
		catch (IOException ex)
		{
			ex.printStackTrace();
			return false;
		}
	}
}