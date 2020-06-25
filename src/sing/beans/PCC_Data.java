package sing.beans;

import java.time.LocalDateTime;

public class PCC_Data
{
	private String codiceProdotto = "";
	private String codiceFornitore = "";
	private String lotto = "";
	private double pesoLotto = 0d;
	private LocalDateTime dataInserimento = null;
	private String collocazione = "";
	private LocalDateTime dataFine = null;
	
	public String getCodiceProdotto()
	{
		return codiceProdotto;
	}
	
	public void setCodiceProdotto(String codiceProdotto)
	{
		this.codiceProdotto = codiceProdotto;
	}
	
	public String getCodiceFornitore()
	{
		return codiceFornitore;
	}
	
	public void setCodiceFornitore(String codiceFornitore)
	{
		this.codiceFornitore = codiceFornitore;
	}
	
	public String getLotto()
	{
		return lotto;
	}
	
	public void setLotto(String lotto)
	{
		this.lotto = lotto;
	}
	
	public double getPesoLotto()
	{
		return pesoLotto;
	}
	
	public void setPesoLotto(double pesoLotto)
	{
		this.pesoLotto = pesoLotto;
	}
	
	public LocalDateTime getDataInserimento()
	{
		return dataInserimento;
	}
	
	public void setDataInserimento(LocalDateTime dataInserimento)
	{
		this.dataInserimento = dataInserimento;
	}
	
	public String getCollocazione()
	{
		return collocazione;
	}
	
	public void setCollocazione(String collocazione)
	{
		this.collocazione = collocazione;
	}
	
	public LocalDateTime getDataFine()
	{
		return dataFine;
	}
	
	public void setDataFine(LocalDateTime dataFine)
	{
		this.dataFine = dataFine;
	}
}