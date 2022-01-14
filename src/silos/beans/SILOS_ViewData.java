package silos.beans;

import javafx.scene.control.Label;
import javafx.scene.image.ImageView;
import javafx.scene.shape.Circle;

public class SILOS_ViewData
{
	private Circle silos = null;
	private Label lblSilos = null;
	private ImageView gsPadre = null;
	
	public Circle getSilos()
	{
		return silos;
	}
	
	public void setSilos(Circle silos)
	{
		this.silos = silos;
	}
	
	public Label getLblSilos()
	{
		return lblSilos;
	}
	
	public void setLblSilos(Label lblSilos)
	{
		this.lblSilos = lblSilos;
	}
	
	public ImageView getGsPadre()
	{
		return gsPadre;
	}
	
	public void setGsPadre(ImageView gsPadre)
	{
		this.gsPadre = gsPadre;
	}
}