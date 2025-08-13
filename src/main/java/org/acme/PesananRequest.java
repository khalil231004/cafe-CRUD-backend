package org.acme;

import java.util.Map;

public class PesananRequest {
    public Integer noMeja;
    public String pelanggan;
    public Map<Long, Integer> items; // menuId -> quantity
}