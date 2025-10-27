import java.io.*;
import java.net.Socket;
import java.util.ArrayList;

import org.json.JSONObject;

public class Handler
{
	private ArrayList usernames;
	private ClientConnection clientConnection;
	/**
	 * this method is invoked by a separate thread
	 */
	public void process(Socket client, ArrayList<ClientConnection> usernames) throws java.io.IOException {
		BufferedWriter toClient = null;
		BufferedReader reader = new BufferedReader(new InputStreamReader(client.getInputStream()));
		this.usernames = usernames;
		int count = 0;

		try {
			toClient = new BufferedWriter(new OutputStreamWriter(client.getOutputStream()));



			while (true) {

				String command = reader.readLine();
				if(command != null) {
					System.out.println(command);
					//System.out.println(usernames.get(0));
					if (command.startsWith("JOIN")) {
						String usr = command.substring(5);
						if (usr.length() > 30 || usr.length()< 3){
							toClient.write( "400 INVALID USERNAME \n");
							toClient.flush();
							break;
						}
						toClient.write("200 OK\n");
						toClient.flush();
						clientConnection = new ClientConnection(usr, toClient);
						usernames.add(clientConnection);

					} else if (command.startsWith("LEAVE")) {
						toClient.write("200 BYE\n");
						toClient.flush();
						usernames.remove(clientConnection);
						for (int i = 0; i < usernames.size(); i++) {
							System.out.println(usernames.get(i).getUsername());
						}
						break;
					} else {

						JSONObject jsonObject = new JSONObject(command.substring(4));
						String header = jsonObject.getString("header") ;
						//System.out.println(jsonObject.toString());
						//System.out.println(header);

						//PARSE TO GET THE HEADER
						//for loop
						if (header.startsWith("@all")) {
							for(ClientConnection x: usernames) {
								if (!jsonObject.get("sender").equals(x.getUsername())) {
									x.getOutputStream().write(jsonObject.toString() + "\n");
									x.getOutputStream().flush();
								}
							}
							toClient.write("200 SENT\n");
							toClient.flush();
						} else {

							String headerusr[] = header.split(" ");


							for (String i : headerusr){
								for(ClientConnection x: usernames){
									if (i.substring(1).equals(x.getUsername())){
										x.getOutputStream().write( jsonObject.toString() + "\n");
										x.getOutputStream().flush();
									}
								}
							}
						}
					}
				}
			}
		}
		catch (IOException ioe) {
			System.err.println(ioe);
		}
		finally {
			// close streams and socket
			if (toClient != null)
				toClient.close();
		}
	}
}

