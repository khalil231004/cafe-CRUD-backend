package org.acme;

import jakarta.transaction.Transactional;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.Response;
import java.util.List;

@Path("/menu")
@Produces("application/json")
@Consumes("application/json")
public class MenuResource {

    @GET
    public List<Menu> getAllMenu() {
        return Menu.listAll(); // Gunakan method dari PanacheEntity
    }

    @POST
    @Transactional
    public Response create(Menu menu) {
        menu.persist();
        return Response.status(201).entity(menu).build();
    }

    @GET
    @Path("/{name}")
    public Response getByName(@PathParam("name") String name) {
        Menu menu = Menu.findByName(name);
        return menu != null
                ? Response.ok(menu).build()
                : Response.status(404).build();
    }

    @PUT
    @Path("/{name}")
    @Transactional
    public Response update(@PathParam("name") String name, Menu menuUpdate) {
        Menu menu = Menu.findByName(name);
        if (menu == null) return Response.status(404).build();

        menu.name = menuUpdate.name;
        menu.harga = menuUpdate.harga;
        menu.kategori = menuUpdate.kategori;
        return Response.ok(menu).build();
    }

    @DELETE
    @Path("/{name}")
    @Transactional
    public Response delete(@PathParam("name") String name) {
        return Menu.deleteByName(name)
                ? Response.noContent().build()
                : Response.status(404).build();
    }
}