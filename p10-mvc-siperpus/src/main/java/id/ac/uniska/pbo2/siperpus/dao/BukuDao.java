
package id.ac.uniska.pbo2.siperpus.dao;

import id.ac.uniska.pbo2.siperpus.model.Buku;
import java.util.List;

/**
 * Kontrak akses data buku.
 */
public interface BukuDao {

    List<Buku> semua();

    List<Buku> cari(String kataKunci);

    Buku cariId(int id);

    Buku cariKode(String kode);

    Buku tambah(Buku buku);

    void ubah(Buku buku);

    void hapus(int id);
}
