package jfx_table_row;

import javafx.beans.property.SimpleStringProperty;

/**
 * @author t.bernasconi
 */
public class ArriviTRow
{
	private int idArrivo = -1;
	private SimpleStringProperty codice = new SimpleStringProperty("");
	private SimpleStringProperty nome = new SimpleStringProperty("");
	private SimpleStringProperty fornitore = new SimpleStringProperty("");
	private SimpleStringProperty numLotti = new SimpleStringProperty("");
	private SimpleStringProperty pesoLotto = new SimpleStringProperty("");
	private SimpleStringProperty totQta = new SimpleStringProperty("");
	private SimpleStringProperty lotto = new SimpleStringProperty("");
	private SimpleStringProperty dataArrivo = new SimpleStringProperty("");
	private SimpleStringProperty numOrdine = new SimpleStringProperty("");
	private SimpleStringProperty numBollaArrivo = new SimpleStringProperty("");
	private SimpleStringProperty dataBollaArrivo = new SimpleStringProperty("");
	
	public int getIdArrivo()
	{
		return idArrivo;
	}
	
	public void setIdArrivo(int idArrivo)
	{
		this.idArrivo = idArrivo;
	}
	
	public String getCodice()
	{
		return codice.get();
	}
	
	public void setCodice(String codice)
	{
		this.codice.set(codice);
	}
	
	public String getNome()
	{
		return nome.get();
	}
	
	public void setNome(String nome)
	{
		this.nome.set(nome);
	}
	
	public String getFornitore()
	{
		return fornitore.get();
	}
	
	public void setFornitore(String fornitore)
	{
		this.fornitore.set(fornitore);
	}
	
	public String getNumLotti()
	{
		return numLotti.get();
	}
	
	public void setNumLotti(String numLotti)
	{
		this.numLotti.set(numLotti);
	}
	
	public String getPesoLotto()
	{
		return pesoLotto.get();
	}
	
	public void setPesoLotto(String pesoLotto)
	{
		this.pesoLotto.set(pesoLotto);
	}
	
	public String getTotQta()
	{
		return totQta.get();
	}
	
	public void setTotQta(String totQta)
	{
		this.totQta.set(totQta);
	}
	
	public String getLotto()
	{
		return lotto.get();
	}
	
	public void setLotto(String lotto)
	{
		this.lotto.set(lotto);
	}
	
	public String getDataArrivo()
	{
		return dataArrivo.get();
	}
	
	public void setDataArrivo(String dataArrivo)
	{
		this.dataArrivo.set(dataArrivo);
	}
	
	public String getNumOrdine()
	{
		return numOrdine.get();
	}
	
	public void setNumOrdine(String numOrdine)
	{
		this.numOrdine.set(numOrdine);
	}
	
	public String getNumBollaArrivo()
	{
		return numBollaArrivo.get();
	}
	
	public void setNumBollaArrivo(String numBollaArrivo)
	{
		this.numBollaArrivo.set(numBollaArrivo);
	}
	
	public String getDataBollaArrivo()
	{
		return dataBollaArrivo.get();
	}
	
	public void setDataBollaArrivo(String dataBollaArrivo)
	{
		this.dataBollaArrivo.set(dataBollaArrivo);
	}
}