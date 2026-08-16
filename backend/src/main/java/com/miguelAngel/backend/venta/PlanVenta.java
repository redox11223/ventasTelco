package com.miguelAngel.backend.venta;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum PlanVenta {
  SIN_PLAN("Sin plan"),
  INTERNET_50_MBPS("Internet 50 Mbps"),
  INTERNET_100_MBPS("Internet 100 Mbps"),
  INTERNET_150_MBPS("Internet 150 Mbps"),
  INTERNET_200_MBPS("Internet 200 Mbps"),
  INTERNET_300_MBPS("Internet 300 Mbps"),
  INTERNET_400_MBPS("Internet 400 Mbps"),
  INTERNET_500_MBPS("Internet 500 Mbps"),
  INTERNET_600_MBPS("Internet 600 Mbps");

  private final String etiqueta;
}
