package com.vaultfx.web;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class SpaForwardController {
  @GetMapping(value = {"/", "/dashboard", "/positions", "/trades", "/counterparties", "/notifications", "/rates", "/audit", "/reports", "/settings"})
  public String forward() {
    return "forward:/index.html";
  }
}

