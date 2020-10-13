package arrivi.beans;

import fornitore.beans.Fornitore;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Comparator;

/**
 * @author t.bernasconi
 */
public class ControlloDDTDati
{
	private int id = -1;
	private String ddtNumero = "";
	private LocalDate ddtData = null;
	private LocalDateTime tsInserimento = null;
	private LocalDate dataArrivo = null;
	private Fornitore fornitore = null;
	private boolean checked = false;
	private ArrayList<ControlloDDTOrdine> al_dati_ordini = new ArrayList<>();
	private String utenteInserimento = "";
	private String rifFornitore = "";
	
	public int getId()
	{
		return id;
	}
	
	public void setId(int id)
	{
		this.id = id;
	}
	
	public String getUtenteInserimento()
	{
		return utenteInserimento;
	}
	
	public void setUtenteInserimento(String utenteInserimento)
	{
		this.utenteInserimento = utenteInserimento;
	}
	
	public String getDdtNumero()
	{
		return ddtNumero;
	}
	
	public void setDdtNumero(String ddtNumero)
	{
		this.ddtNumero = ddtNumero;
	}
	
	public LocalDate getDdtData()
	{
		return ddtData;
	}
	
	public void setDdtData(LocalDate ddtData)
	{
		this.ddtData = ddtData;
	}
	
	public LocalDateTime getTsInserimento()
	{
		return tsInserimento;
	}
	
	public void setTsInserimento(LocalDateTime tsInserimento)
	{
		this.tsInserimento = tsInserimento;
	}
	
	public LocalDate getDataArrivo()
	{
		return dataArrivo;
	}
	
	public void setDataArrivo(LocalDate dataArrivo)
	{
		this.dataArrivo = dataArrivo;
	}
	
	public Fornitore getFornitore()
	{
		return fornitore;
	}
	
	public void setFornitore(Fornitore fornitore)
	{
		this.fornitore = fornitore;
	}
	
	public boolean isChecked()
	{
		return checked;
	}
	
	public void setChecked(boolean checked)
	{
		this.checked = checked;
	}
	
	public void addOrdineData(ControlloDDTOrdine ordiniData)
	{
		al_dati_ordini.add(ordiniData);
	}
	
	public void setListaDatiOrdini(ArrayList<ControlloDDTOrdine> al_ordini)
	{
		al_dati_ordini = al_ordini;
	}
	
	public ArrayList<ControlloDDTOrdine> getListaOrdini()
	{
		return al_dati_ordini;
	}
	
	public void sortListaDatiOrdini()
	{
		al_dati_ordini.sort(Comparator.comparing(ControlloDDTOrdine::getIdProdottiIn));
	}

	public String getRifFornitore() {
		return rifFornitore;
	}

	public void setRifFornitore(String rifFornitore) {
		this.rifFornitore = rifFornitore;
	}
}