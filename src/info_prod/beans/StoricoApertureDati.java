package info_prod.beans;

import java.time.LocalDateTime;

public class StoricoApertureDati
{
	private String lotto = "";
	private String collocazione = "";
	private double kgAperti = 0;
	private String utente ="";
	private String utenteCarica;
	private String utenteCarico ="";
	private LocalDateTime dataApertura = null;
	private LocalDateTime dataFine = null;
	
	public String getLotto()
	{
		return lotto;
	}
	
	public void setLotto(String lotto)
	{
		this.lotto = lotto;
	}
	
	public double getKgAperti()
	{
		return kgAperti;
	}
	
	public void setKgAperti(double kgAperti)
	{
		this.kgAperti = kgAperti;
	}
	
	public void addKgAperti(double kgAperti)
	{
		this.kgAperti += kgAperti;
	}
	
	public LocalDateTime getDataApertura()
	{
		return dataApertura;
	}
	
	public void setDataApertura(LocalDateTime dataApertura)
	{
		this.dataApertura = dataApertura;
	}
	
	public LocalDateTime getDataFine()
	{
		return dataFine;
	}
	
	public void setDataFine(LocalDateTime dataFine)
	{
		this.dataFine = dataFine;
	}
	
	public String getCollocazione()
	{
		return collocazione;
	}
	
	public void setCollocazione(String collocazione)
	{
		this.collocazione = collocazione;
	}
	
	public String getUtente()
	{
		return utente;
	}
	
	public void setUtente(String utente)
	{
		this.utente = utente;
	}
	
	public String getUtenteCarica() 	{ 		return utenteCarica;	}
	
	public void setUtenteCarica(String utenteCarica) 	{ 		this.utenteCarica = utenteCarica; 	}
	
}
