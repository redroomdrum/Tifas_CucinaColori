package jfx_table_row;

import javafx.beans.property.SimpleStringProperty;

public class OrdiniInsProdTRow
{
	private int idOrdine = -1;
	private SimpleStringProperty numeroOrdine = new SimpleStringProperty("");
	private SimpleStringProperty codiceProdotto = new SimpleStringProperty("");
	private SimpleStringProperty nomeProdotto = new SimpleStringProperty("");
	private SimpleStringProperty lotto = new SimpleStringProperty("");
	private SimpleStringProperty qtaLotti = new SimpleStringProperty("");
	private SimpleStringProperty pesoLotto = new SimpleStringProperty("");
	
	public int getIdOrdine()
	{
		return idOrdine;
	}
	
	public void setIdOrdine(int idOrdine)
	{
		this.idOrdine = idOrdine;
	}
	
	public String getNumeroOrdine()
	{
		return numeroOrdine.get();
	}
	
	public void setNumeroOrdine(String numeroOrdine)
	{
		this.numeroOrdine.set(numeroOrdine);
	}
	
	public String getCodiceProdotto()
	{
		return codiceProdotto.get();
	}
	
	public void setCodiceProdotto(String codiceProdotto)
	{
		this.codiceProdotto.set(codiceProdotto);
	}
	
	public String getNomeProdotto()
	{
		return nomeProdotto.get();
	}
	
	public void setNomeProdotto(String nomeProdotto)
	{
		this.nomeProdotto.set(nomeProdotto);
	}
	
	public String getLotto()
	{
		return lotto.get();
	}
	
	public void setLotto(String lotto)
	{
		this.lotto.set(lotto);
	}
	
	public String getQtaLotti()
	{
		return qtaLotti.get();
	}
	
	public void setQtaLotti(String qtaLotti)
	{
		this.qtaLotti.set(qtaLotti);
	}
	
	public String getPesoLotto()
	{
		return pesoLotto.get();
	}
	
	public void setPesoLotto(String pesoLotto)
	{
		this.pesoLotto.set(pesoLotto);
	}
}
