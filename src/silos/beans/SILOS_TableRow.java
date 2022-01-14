package silos.beans;

import javafx.beans.property.SimpleStringProperty;

public class SILOS_TableRow
{
	private SimpleStringProperty idSilos = new SimpleStringProperty("");
	private SimpleStringProperty codiceProd = new SimpleStringProperty("");
	private SimpleStringProperty nomeProd = new SimpleStringProperty("");
	
	public String getIdSilos()
	{
		return idSilos.get();
	}
	
	public SimpleStringProperty idSilosProperty()
	{
		return idSilos;
	}
	
	public void setIdSilos(String idSilos)
	{
		this.idSilos.set(idSilos);
	}
	
	public String getCodiceProd()
	{
		return codiceProd.get();
	}
	
	public SimpleStringProperty codiceProdProperty()
	{
		return codiceProd;
	}
	
	public void setCodiceProd(String codiceProd)
	{
		this.codiceProd.set(codiceProd);
	}
	
	public String getNomeProd()
	{
		return nomeProd.get();
	}
	
	public SimpleStringProperty nomeProdProperty()
	{
		return nomeProd;
	}
	
	public void setNomeProd(String nomeProd)
	{
		this.nomeProd.set(nomeProd);
	}
}