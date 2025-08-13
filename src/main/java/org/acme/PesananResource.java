package org.acme;

import jakarta.transaction.Transactional;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import org.acme.entity.Pesanan;

import java.util.List;
import java.util.stream.Collectors;

@Path("/pesanan")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class PesananResource {

    @GET
    @Path("/aktif")
    public List<PesananDTO> getPesananAktif() {
        return Pesanan.list("status", "aktif").stream()
                .map(pesanan -> convertToDTO((Pesanan) pesanan))
                .collect(Collectors.toList());
    }

    @POST
    @Transactional
    public Response create(PesananDTO dto) {
        // Validasi input lebih ketat
        if (dto.noMeja == null || dto.noMeja <= 0 ||
                dto.items == null || dto.items.isEmpty()) {
            return Response.status(Response.Status.BAD_REQUEST)
                    .entity("{\"error\":\"Nomor meja dan items harus diisi\"}")
                    .build();
        }

        // Cek apakah meja sudah ada pesanan aktif
        if (Pesanan.count("noMeja = ?1 and status = 'aktif'", dto.noMeja) > 0) {
            return Response.status(Response.Status.CONFLICT)
                    .entity("{\"error\":\"Meja ini sudah memiliki pesanan aktif\"}")
                    .build();
        }

        // Buat pesanan baru
        Pesanan pesanan = new Pesanan();
        pesanan.noMeja = dto.noMeja;
        pesanan.pelanggan = dto.pelanggan;

        // Tambahkan items
        for (ItemPesananDTO itemDto : dto.items) {
            if (itemDto.qty == null || itemDto.qty <= 0) continue;

            Menu menu = Menu.findByName(itemDto.menuName);
            if (menu == null) {
                return Response.status(Response.Status.BAD_REQUEST)
                        .entity("{\"error\":\"Menu '" + itemDto.menuName + "' tidak ditemukan\"}")
                        .build();
            }

            ItemPesanan item = new ItemPesanan();
            item.menu = menu;
            item.qty = itemDto.qty;
            pesanan.addItem(item);
        }

        // Validasi minimal 1 item valid
        if (pesanan.items == null || pesanan.items.isEmpty()) {
            return Response.status(Response.Status.BAD_REQUEST)
                    .entity("{\"error\":\"Pesanan harus memiliki minimal 1 item valid\"}")
                    .build();
        }

        pesanan.persist();
        return Response.status(Response.Status.CREATED)
                .entity(convertToDTO(pesanan))
                .build();
    }
    @POST
    @Path("/{noMeja}/bayar")
    @Transactional
    @Produces(MediaType.APPLICATION_JSON)
    public Response bayarPesanan(@PathParam("noMeja") Integer noMeja) {
        try {
            // Proses pembayaran
            Pesanan pesanan = Pesanan.find("noMeja = ?1 and status = 'aktif'", noMeja).firstResult();

            if (pesanan == null) {
                return Response.status(Response.Status.NOT_FOUND)
                        .entity("{\"error\":\"Pesanan tidak ditemukan\"}")
                        .build();
            }

            pesanan.status = "selesai";
            pesanan.persist();

            // Return JSON yang valid
            return Response.ok()
                    .entity("{\"status\":\"success\",\"message\":\"Pembayaran berhasil\",\"noMeja\":" + noMeja + "}")
                    .build();
        } catch (Exception e) {
            return Response.serverError()
                    .entity("{\"error\":\"" + e.getMessage() + "\"}")
                    .build();
        }
    }

    private PesananDTO convertToDTO(Pesanan pesanan) {
        PesananDTO dto = new PesananDTO();
        dto.noMeja = pesanan.noMeja;
        dto.pelanggan = pesanan.pelanggan;

        dto.items = pesanan.items.stream()
                .map(item -> {
                    ItemPesananDTO itemDto = new ItemPesananDTO();
                    itemDto.menuName = item.menu.name;
                    itemDto.harga = item.menu.harga;
                    itemDto.qty = item.qty;
                    return itemDto;
                })
                .collect(Collectors.toList());

        dto.total = dto.items.stream()
                .mapToInt(item -> item.harga * item.qty)
                .sum();

        return dto;
    }
}