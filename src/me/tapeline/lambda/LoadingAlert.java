package me.tapeline.lambda;

import javax.microedition.lcdui.Alert;
import javax.microedition.lcdui.AlertType;
import javax.microedition.lcdui.Gauge;

public class LoadingAlert extends Alert {
	
	public LoadingAlert(String title, String body) {
		super(
				title,
				body,
				null,
				AlertType.INFO
		);
		Gauge gauge = new Gauge(null, false, -1, 2);
		this.setIndicator(gauge);
	}

}
