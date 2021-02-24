package prodotti_giac_premio.beans;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.TreeMap;

/**
 * @author t.bernasconi
 */
public class PPG_ProdottoDati
{
	private String codice = "";
	private String nome = "";
	private String fornitore = "";
	private String lotto = "";
	private final TreeMap<LocalDate, PPG_GiacData> tmGiacenzaMese = new TreeMap<>();
	
	public String getCodice()
	{
		return codice;
	}
	
	public void setCodice(String codice)
	{
		this.codice = codice;
	}
	
	public String getNome()
	{
		return nome;
	}
	
	public void setNome(String nome)
	{
		this.nome = nome;
	}
	
	public TreeMap<LocalDate, PPG_GiacData> getTmGiacenzaMese()
	{
		return tmGiacenzaMese;
	}
	
	public void addGiacenza(LocalDate data, LocalDateTime ts_inserimento, Double giac, String lotto)
	{
		PPG_GiacData ppgGiacData = new PPG_GiacData();
		
		ppgGiacData.setTsInserimento(ts_inserimento);
		ppgGiacData.setGiacenza(giac);
		ppgGiacData.setLotto(lotto);
		
		tmGiacenzaMese.put(data, ppgGiacData);
	}
	
	public String getFornitore()
	{
		return fornitore;
	}
	
	public void setFornitore(String fornitore)
	{
		this.fornitore = fornitore;
	}
	
	public String getLotto()
	{
		return lotto;
	}
	
	public void setLotto(String lotto)
	{
		this.lotto = lotto;
	}
}