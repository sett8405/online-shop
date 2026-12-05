from uml import *

# ------------------------------------------------------------ catalog strategies
N = [cls("CatalogService", None, [
    "+ filterProducts(filters : List<ProductFilter>) : List<Product>",
    "+ sortProducts(s : ProductSortStrategy) : List<Product>"], kind="service"),
    cls("ProductFilter", None, ["+ matches(p : Product) : boolean"], kind="port",
        stereo="interface", italic=True),
    cls("ProductSortStrategy", None, ["+ name() : String", "+ comparator() : Comparator<Product>"],
        kind="port", stereo="interface", italic=True),
    cls("CategoryFilter", ["- categoryId : String"], ["+ CategoryFilter(c : Category)"], kind="catalog"),
    cls("PriceRangeFilter", ["- minPrice : Optional<Money>", "- maxPrice : Optional<Money>"],
        ["+ PriceRangeFilter(min, max)  {min <= max}"], kind="catalog"),
    cls("BrandFilter", ["- brand : String"], None, kind="catalog"),
    cls("MinimumRatingFilter", ["- minimum : Rating"], None, kind="catalog"),
    cls("InStockFilter", None, None, kind="catalog"),
]
for n, lab in [("CheapestFirst", "CHEAPEST"), ("MostExpensiveFirst", "MOST_EXPENSIVE"),
               ("NewestFirst", "NEWEST"), ("MostPopularFirst", "MOST_POPULAR"),
               ("HighestRatedFirst", "HIGHEST_RATED")]:
    N.append(cls(n, None, [f'+ name() : String  {{"{lab}"}}'], kind="catalog"))
E = [dep("CatalogService", "ProductFilter", "«use»"), dep("CatalogService", "ProductSortStrategy", "«use»")]
for n in ["CategoryFilter", "PriceRangeFilter", "BrandFilter", "MinimumRatingFilter", "InStockFilter"]:
    E.append(f'"ProductFilter" -> "{n}" [dir=back, arrowtail=onormal, style=dashed, arrowsize=1.1];')
for n in ["CheapestFirst", "MostExpensiveFirst", "NewestFirst", "MostPopularFirst", "HighestRatedFirst"]:
    E.append(f'"ProductSortStrategy" -> "{n}" [dir=back, arrowtail=onormal, style=dashed, arrowsize=1.1];')
src = header("catalog", nodesep=0.3, ranksep=0.6)
src += '  "CatalogService";\n'
src += cluster("cat", "package org.example.service.catalog", "\n    ".join(N[1:]),
               color="#3A8F84", fill="#FBFEFD")
src += "  " + N[0] + "\n  " + "\n  ".join(E) + """
  { rank=same; ProductFilter; ProductSortStrategy; }
  { rank=same; CategoryFilter; PriceRangeFilter; BrandFilter; MinimumRatingFilter; InStockFilter; }
  { rank=same; CheapestFirst; MostExpensiveFirst; NewestFirst; MostPopularFirst; HighestRatedFirst; }
  CategoryFilter -> CheapestFirst [style=invis]; InStockFilter -> HighestRatedFirst [style=invis];
  PriceRangeFilter -> MostExpensiveFirst [style=invis]; MinimumRatingFilter -> MostPopularFirst [style=invis];
}
"""
render(src, "/home/claude/diagrams/out/class_catalog", 2.0)

# ------------------------------------------------------------ presentation
C = [
    cls("ShopCli", ["- io : ConsoleIO", "- authentication : AuthenticationService",
                    "- guestMenu : Menu", "- roleMenus : Map<UserRole, Menu>"],
        ["+ run() : void", "- currentMenu() : Menu"], kind="cli"),
    cls("Menu", ["- title : String", "- zeroLabel : String", "- labels : List<String>",
                 "- actions : List<Runnable>"],
        ["+ main(title, io) : Menu  {static}", "+ sub(title, io) : Menu  {static}",
         "+ option(label, action : Runnable) : Menu", "+ showOnce() : boolean", "+ loop() : void"],
        kind="cli"),
    cls("ConsoleIO", ["- scanner : Scanner", "- out : PrintStream", "- open : boolean"],
        ["+ readLine(prompt) : String", "+ readInt(prompt) : int",
         "+ chooseOption(title, zeroLabel, options) : int", "+ readYesNo(prompt) : boolean",
         "+ readOptional(prompt) : Optional<String>", "+ readMoney(prompt) : Money",
         "+ runAction(action : Runnable) : void", "+ printError(message) : void",
         "+ isOpen() : boolean"], kind="cli"),
    cls("ConsoleViews", ["+ DATE_FORMAT : DateTimeFormatter  {static}"],
        ["+ printProducts(list) : void", "+ printOrderList(list) : void",
         "+ printOrderDetails(o) : void", "+ printAttempt(a) : void",
         "+ printReviews(list) : void", "+ printAddresses(list) : void",
         "+ printCategories(list) : void"], kind="cli"),
    cls("ShopCliFactory", None, ["+ create(io, s : ShopServices, sorts : List<ProductSortStrategy>) : ShopCli  {static}"], kind="cli"),
    cls("ShopServices", ["authentication, accounts, passwordRecovery,", "addresses, categories, catalog, carts,",
                         "orders, payments, reviews, inventory,", "productManagement, orderManagement"],
        None, kind="cli", stereo="record"),
]
menus = {
    "AccountMenu": (["+ open()", "+ register()", "+ login()", "+ logout()", "+ recoverPassword()"],
                    "AccountService, AuthenticationService,\\nPasswordRecoveryService"),
    "AddressMenu": (["+ open()"], "AddressService"),
    "CatalogMenu": (["+ open()"], "CatalogService, CategoryService,\\nReviewService, ProductSortStrategy"),
    "CartMenu": (["+ open()"], "CartService, CatalogService"),
    "OrderMenu": (["+ open()"], "OrderService, AddressService,\\nPaymentService"),
    "PaymentMenu": (["+ open()"], "PaymentService"),
    "ReviewMenu": (["+ open()"], "ReviewService"),
    "ProductManagementMenu": (["+ open()"], "InventoryService,\\nProductManagementService, CategoryService"),
    "OrderManagementMenu": (["+ open()"], "OrderManagementService"),
}
M = [cls(n, None, ops, kind="cli") for n, (ops, _) in menus.items()]
R = [cls("Main", None, ["+ main(args : String[]) : void  {static}", "- buildApplication() : ShopCli  {static}"],
         kind="root"),
     cls("DemoData", None, ["~ load(accounts, authentication, categories, products) : void  {static}"],
         kind="root")]
svc = '"svc" [shape=folder, style=filled, fillcolor="#EAF2FB", fontsize=10, label="package org.example.service\\n(application services)"];'
infra = '"inf" [shape=folder, style=filled, fillcolor="#F6F6F6", fontsize=10, label="package org.example.infrastructure"];'

E = [
    assoc("ShopCli", "Menu", "guestMenu, roleMenus", None, "1..*"),
    assoc("ShopCli", "ConsoleIO", "io", None, "1"),
    assoc("Menu", "ConsoleIO", "io", None, "1", constraint="false"),
    assoc("ConsoleViews", "ConsoleIO", "io", None, "1"),
    dep("ShopCliFactory", "ShopCli", "«create»"),
    dep("ShopCliFactory", "ShopServices", "«use»"),
    dep("Main", "ShopCliFactory", "«use»"),
    dep("Main", "DemoData", "«use»"),
    dep("Main", "inf", "«create»"),
    dep("Main", "svc", "«create»"),
    dep("ShopServices", "svc", None),
]
E.append('"ShopCliFactory" -> "CatalogMenu" [arrowhead=vee, style=dashed, label="«create»", fontsize=9, lhead="cluster_menu"];')
E.append('"OrderManagementMenu" -> "Menu" [arrowhead=vee, style=dashed, label="«use»", fontsize=9, ltail="cluster_menu"];')
E.append('"ReviewMenu" -> "ConsoleViews" [arrowhead=vee, style=dashed, label="«use»", fontsize=9, ltail="cluster_menu"];')
E.append('"PaymentMenu" -> "svc" [arrowhead=vee, style=dashed, label="«use»", fontsize=9, ltail="cluster_menu"];')

menu_body = "\n    ".join(M)
src = header("cli", nodesep=0.3, ranksep=0.7, extra=", compound=true")
src += cluster("root", "package org.example", "\n    ".join(R), color="#777777", fill="#FAFAFA")
src += cluster("cli", "package org.example.cli", "\n    ".join(C) + "\n" +
               cluster("menu", "package org.example.cli.menu", menu_body, color="#B85C5C", fill="#FFFCFC"),
               color="#B85C5C", fill="#FFFBFB")
src += "  " + svc + "\n  " + infra + "\n  " + "\n  ".join(E)
src += """
  note [shape=note, fontsize=9, style=filled, fillcolor="#FFFFF0", label="Each feature menu builds a sub-menu with Menu.sub(...).option(...).loop()\\land calls only the services it needs:\\l""" + "".join(f"{n}: {s.replace(chr(92)+'n',' ')}\\l" for n, (_, s) in menus.items()) + """"];
  { rank=same; AccountMenu; AddressMenu; CatalogMenu; CartMenu; OrderMenu; }
  { rank=same; PaymentMenu; ReviewMenu; ProductManagementMenu; OrderManagementMenu; }
  AccountMenu -> PaymentMenu [style=invis]; OrderMenu -> OrderManagementMenu [style=invis];
  { rank=same; svc; note; Menu; ConsoleViews; }
}
"""
render(src, "/home/claude/diagrams/out/class_cli", 2.0)
