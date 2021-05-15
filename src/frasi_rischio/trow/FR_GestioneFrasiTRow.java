package frasi_rischio.trow;

import javafx.beans.property.SimpleStringProperty;
import metodiFX.jfx.beans.ImageColumnProperty;

public class FR_GestioneFrasiTRow
{
	private SimpleStringProperty codice = new SimpleStringProperty("");
	private SimpleStringProperty descrizione = new SimpleStringProperty("");
	private ImageColumnProperty edit = new ImageColumnProperty();
	private ImageColumnProperty delete = new ImageColumnProperty();
	
	public String getCodice()
	{
		return codice.get();
	}
	
	public SimpleStringProperty codiceProperty()
	{
		return codice;
	}
	
	public void setCodice(String codice)
	{
		this.codice.set(codice);
	}
	
	public String getDescrizione()
	{
		return descrizione.get();
	}
	
	public SimpleStringProperty descrizioneProperty()
	{
		return descrizione;
	}
	
	public void setDescrizione(String descrizione)
	{
		this.descrizione.set(descrizione);
	}
	
	public ImageColumnProperty getEdit()
	{
		return edit;
	}
	
	public void setEdit(ImageColumnProperty edit)
	{
		this.edit = edit;
	}
	
	public ImageColumnProperty getDelete()
	{
		return delete;
	}
	
	public void setDelete(ImageColumnProperty delete)
	{
		this.delete = delete;
	}
}