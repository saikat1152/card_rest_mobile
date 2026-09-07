package com.jbl.api.bangla.qr.tccUtility;

import java.io.IOException;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import com.temenos.tocf.tcc.TCCFactory;
import com.temenos.tocf.tcc.TCClientException;
import com.temenos.tocf.tcc.TCConnection;
import com.temenos.tocf.tcc.TCRequest;
import com.temenos.tocf.tcc.TCResponse;

@Component
public class TccUtility {

	private final boolean bValidate = false;

	private final String channel; // Channel Name from channel.xml, resolved per active profile

	private final String sCharSet = null;

	private final TCCFactory tcf;

	public TccUtility(@Value("${channel}") String channel) throws IOException {

		this.tcf = TCCFactory.getInstance();

		this.channel = channel;
		

	}

	/*
	 * 400 = ERROR IN SENDING REQUEST 401 = CANNOT PING THE TC SERVER 402 = REQUEST
	 * NOT VALID 403 = INTERNAL ERROR
	 */

	public String sendRequest(String sRequest) {
		String sResponse = "400";

		

		try {
			System.out.println("---------Channel Name: " + channel);
			TCConnection tcConnection = tcf.createTCConnection(channel);

			tcConnection.setMaximumRetryCount(1);
			tcConnection.setRetryInterval(2);

			/*
			 * Ping the TCS
			 */
			boolean bPing = tcConnection.ping();

			if (!bPing) {
				sResponse = "401";
			} else {

				TCRequest tcSendRequest = null;

				// OFS
				if (sCharSet != null) {
					String charsetOFS = new String(sRequest.getBytes(sCharSet));
					tcSendRequest = tcf.createOfsRequest(charsetOFS, bValidate);
				} else {
					tcSendRequest = tcf.createOfsRequest(sRequest, bValidate);
				}

				if (!tcSendRequest.isValid()) {
					sResponse = "402";
				} else {

					TCResponse tcResponse = null;

					tcResponse = tcSendRequest.send(tcConnection);

					String strOFSError = null;

					long nError = tcResponse.getErrorCode();
					if (nError != 0) {
						strOFSError = tcResponse.getErrorMessage();
					}
					sResponse = tcResponse.getOFSString();
				}

			}
			/**
			 * Close the connection.
			 */
			tcConnection.close();

		} catch (TCClientException tcEx) {
			tcEx.printStackTrace();
			sResponse = "403";
		} catch (Exception ex) {
			sResponse = "403";
		}
		return sResponse;
	}

}
