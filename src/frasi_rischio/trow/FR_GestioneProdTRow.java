package frasi_rischio.trow;

import javafx.beans.property.SimpleStringProperty;
import metodiFX.jfx.beans.ImageColumnProperty;

public class FR_GestioneProdTRow
{
	private SimpleStringProperty codice = new SimpleStringProperty("");
	private SimpleStringProperty nome = new SimpleStringProperty("");
	private SimpleStringProperty fornitore = new SimpleStringProperty("");
	private SimpleStringProperty frasi = new SimpleStringProperty("");
	private ImageColumnProperty edit = new ImageColumnProperty();
	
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
	
	public String getNome()
	{
		return nome.get();
	}
	
	public SimpleStringProperty nomeProperty()
	{
		return nome;
	}
	
	public void setNome(String nome)
	{
		this.nome.set(nome);
	}
	
	public String getFornitore()
	{
		return fornitore.get();
	}
	
	public SimpleStringProperty fornitoreProperty()
	{
		return fornitore;
	}
	
	public void setFornitore(String fornitore)
	{
		this.fornitore.set(fornitore);
	}
	
	public String getFrasi()
	{
		return frasi.get();
	}
	
	public SimpleStringProperty frasiProperty()
	{
		return frasi;
	}
	
	public void setFrasi(String frasi)
	{
		this.frasi.set(frasi);
	}
	
	public ImageColumnProperty getEdit()
	{
		return edit;
	}
	
	public void setEdit(ImageColumnProperty edit)
	{
		this.edit = edit;
	}
}