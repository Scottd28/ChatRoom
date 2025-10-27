import java.net.Socket;
import java.util.ArrayList;

public class Connection implements Runnable
{
	private Socket client;
	private static Handler handler = new Handler();

	private ArrayList usrnames;

	public Connection(Socket client, ArrayList usernames) {
		this.client = client;
		usrnames = usernames;
	}




	/**
	 * This method runs in a separate thread.
	 */	
	public void run() { 
		try {
			handler.process(client, usrnames);
		}
		catch (java.io.IOException ioe) {
			System.err.println(ioe);
		}
	}
}

