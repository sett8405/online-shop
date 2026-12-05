from uml import *

S = []  # services
S.append(cls("AuthenticationService", [
    "- users : UserRepository", "- hasher : PasswordHasher",
    "- currentUserId : Optional<String>"], [
    "+ login(identifier, password) : ProfileView", "+ logout() : void",
    "+ currentProfile() : Optional<ProfileView>", "+ requireUserId() : String",
    "+ requireCustomerId() : String", "+ requireAdminId() : String"], kind="service"))
S.append(cls("AccountService", [
    "- users : UserRepository", "- hasher : PasswordHasher",
    "- currentUser : CurrentUserProvider"], [
    "+ register(email, phone, password) : ProfileView",
    "+ registerAdmin(email, phone, password) : ProfileView",
    "+ getProfile() : ProfileView", "+ updateProfile(name, email, phone) : void"],
    kind="service"))
S.append(cls("PasswordRecoveryService", [
    "- users : UserRepository", "- hasher : PasswordHasher",
    "- resetCodes : Map<String, String>", "- resetExpiry : Map<String, Instant>"], [
    "+ requestPasswordRecovery(identifier) : String",
    "+ resetPassword(identifier, code, newPassword) : void"], kind="service"))
S.append(cls("AddressService", [
    "- users : UserRepository", "- currentUser : CurrentUserProvider"], [
    "+ addAddress(details, title, makeDefault) : SavedAddress",
    "+ updateAddress(id, details, title, makeDefault) : void",
    "+ deleteAddress(id) : void", "+ getAddresses() : List<SavedAddress>"], kind="service"))
S.append(cls("CategoryService", ["- categories : CategoryRepository"], [
    "+ addCategory(c : Category) : void", "+ getActiveCategories() : List<Category>",
    "+ getCategory(id) : Category"], kind="service"))
S.append(cls("CatalogService", [
    "- products : ProductRepository", "- categories : CategoryRepository"], [
    "+ getActiveProducts() : List<Product>", "+ getProductDetails(id) : Product",
    "+ searchProducts(keyword) : List<Product>",
    "+ filterProducts(filters : List<ProductFilter>) : List<Product>",
    "+ sortProducts(s : ProductSortStrategy) : List<Product>",
    "+ getProductsByCategory(id) : List<Product>"], kind="service"))
S.append(cls("InventoryService", [
    "- products : ProductRepository", "- currentUser : CurrentUserProvider"], [
    "+ getInventory() : List<Product>", "+ changeStock(productId, delta) : StockChange",
    "+ recordSale(productId, q : Quantity, customerId) : void"], kind="service"))
S.append(cls("ProductManagementService", [
    "- products : ProductRepository", "- categories : CategoryRepository",
    "- currentUser : CurrentUserProvider"], [
    "+ createProduct(name, description, price, stock, brand, images, categoryId) : Product",
    "+ editProduct(id, name, description, price, stock, brand, images, categoryId) : void",
    "+ deactivateProduct(id) : void"], kind="service"))
S.append(cls("CartService", [
    "- carts : CartRepository", "- products : ProductRepository",
    "- currentUser : CurrentUserProvider"], [
    "+ getCart() : Cart", "+ calculateCartTotal() : Money",
    "+ addProduct(productId, amount) : void", "+ changeQuantity(productId, quantity) : void",
    "+ removeProduct(productId) : void", "+ clearCart() : void"], kind="service"))
S.append(cls("OrderService", [
    "- orders : OrderRepository", "- cart : CartReader", "- products : ProductRepository",
    "- stock : StockRecorder", "- addressBook : CustomerAddressBook",
    "- currentUser : CurrentUserProvider"], [
    "+ startCheckout() : Order", "+ selectShippingAddress(orderId, addressId) : void",
    "+ getFinalAmount(orderId) : Money", "+ getOrderHistory() : List<Order>",
    "+ getOrderDetails(orderId) : Order", "+ hasPurchased(customerId, productId) : boolean",
    "+ completePayment(orderId, paymentId, amount) : void"], kind="service"))
S.append(cls("OrderManagementService", [
    "- orders : OrderRepository", "- currentUser : CurrentUserProvider"], [
    "+ getAllOrders() : List<Order>", "+ filterOrdersByStatus(s : OrderStatus) : List<Order>"],
    kind="service"))
S.append(cls("PaymentService", [
    "- attempts : PaymentAttemptRepository", "- orders : OrderPaymentHandler",
    "- gateway : PaymentGateway", "- verifier : PaymentResultVerifier",
    "- currentUser : CurrentUserProvider"], [
    "+ payOrder(orderId) : PaymentAttempt", "+ retryPayment(orderId) : PaymentAttempt",
    "+ getPaymentsOfOrder(orderId) : List<PaymentAttempt>"], kind="service"))
S.append(cls("PaymentResultVerifier", [
    "- gateway : PaymentGateway", "- attempts : PaymentAttemptRepository"], [
    "+ verify(expectedPaymentId, r : PaymentResult) : void"], kind="service"))
S.append(cls("ReviewService", [
    "- products : ProductRepository", "- purchases : PurchaseHistory",
    "- currentUser : CurrentUserProvider"], [
    "+ submitReview(productId, text) : PublicReviewView",
    "+ rateProduct(productId, score) : void",
    "+ getReviews(productId) : List<PublicReviewView>"], kind="service"))

P = []  # ports
def port(name, ops):
    P.append(cls(name, None, ops, kind="port", stereo="interface", italic=True))

port("CurrentUserProvider", ["+ requireUserId() : String", "+ requireCustomerId() : String",
                             "+ requireAdminId() : String"])
port("CustomerAddressBook", ["+ getAddresses() : List<SavedAddress>"])
port("CartReader", ["+ getCart() : Cart"])
port("StockRecorder", ["+ recordSale(productId, q : Quantity, customerId) : void"])
port("PurchaseHistory", ["+ hasPurchased(customerId, productId) : boolean"])
port("OrderPaymentHandler", ["+ getOrderDetails(orderId) : Order",
                             "+ completePayment(orderId, paymentId, amount : Money) : void"])
port("UserRepository", ["+ save(u : User) : void", "+ findById(id) : Optional<User>",
                        "+ findByIdentifier(identifier) : Optional<User>",
                        "+ findAll() : List<User>", "+ count() : int"])
port("ProductRepository", ["+ save(p : Product) : void", "+ findById(id) : Optional<Product>",
                           "+ getById(id) : Product  {default}", "+ findAll() : List<Product>",
                           "+ count() : int"])
port("CategoryRepository", ["+ save(c : Category) : void", "+ findById(id) : Optional<Category>",
                            "+ getById(id) : Category  {default}",
                            "+ findAll() : List<Category>"])
port("CartRepository", ["+ save(c : Cart) : void", "+ findByOwnerId(customerId) : Optional<Cart>",
                        "+ count() : int"])
port("OrderRepository", ["+ save(o : Order) : void", "+ findById(id) : Optional<Order>",
                         "+ findAll() : List<Order>", "+ count() : int"])
port("PaymentAttemptRepository", ["+ save(a : PaymentAttempt) : void",
                                  "+ findById(id) : Optional<PaymentAttempt>",
                                  "+ findByOrderId(orderId) : List<PaymentAttempt>",
                                  "+ findAll() : List<PaymentAttempt>", "+ count() : int"])
port("PasswordHasher", ["+ hash(password) : String",
                        "+ matches(password, storedHash) : boolean"])
port("PaymentGateway", ["+ process(paymentId, amount : Money) : PaymentResult",
                        "+ verify(r : PaymentResult) : boolean"])

I = []  # infrastructure
for n, f in [("InMemoryUserRepository", "- users : Map<String, User>"),
             ("InMemoryProductRepository", "- products : Map<String, Product>"),
             ("InMemoryCategoryRepository", "- categories : Map<String, Category>"),
             ("InMemoryCartRepository", "- cartsByOwner : Map<String, Cart>"),
             ("InMemoryOrderRepository", "- orders : Map<String, Order>"),
             ("InMemoryPaymentAttemptRepository", "- attempts : Map<String, PaymentAttempt>")]:
    I.append(cls(n, [f], None, kind="infra"))
I.append(cls("Sha256PasswordHasher", ["- SALT_BYTES : int = 16  {static}"], None, kind="infra"))
I.append(cls("SimulatedPaymentGateway", ["- FAILURE_PROBABILITY : double = 0.3  {static}",
                                         "- issuedResults : Map<String, PaymentResult>"],
             None, kind="infra"))

H = [cls("DefensiveCopies", None, ["~ copyOf(p : Product) : Product  {static}",
                                   "~ copyOf(o : Order) : Order  {static}",
                                   "~ copyOf(a : PaymentAttempt) : PaymentAttempt  {static}",
                                   "~ copyOf(c : Cart) : Cart  {static}"], kind="service"),
     cls("StockChangeFactory", None, ["~ create(p, type, amount, actorId) : StockChange  {static}"],
         kind="service"),
     cls("PasswordPolicy", ["~ MIN_PASSWORD_LENGTH : int = 8  {static}"],
         ["~ requireValid(password) : void  {static}"], kind="service")]

E = [
    real("AuthenticationService", "CurrentUserProvider"),
    real("AddressService", "CustomerAddressBook"),
    real("CartService", "CartReader"),
    real("InventoryService", "StockRecorder"),
    real("OrderService", "PurchaseHistory"),
    real("OrderService", "OrderPaymentHandler"),
    # ISP role-interface usages
    assoc("OrderService", "CartReader", "cart", None, "1", constraint="false"),
    assoc("OrderService", "StockRecorder", "stock", None, "1", constraint="false"),
    assoc("OrderService", "CustomerAddressBook", "addressBook", None, "1", constraint="false"),
    assoc("PaymentService", "OrderPaymentHandler", "orders", None, "1"),
    assoc("ReviewService", "PurchaseHistory", "purchases", None, "1"),
    assoc("PaymentService", "PaymentResultVerifier", "verifier", None, "1"),
    assoc("PaymentService", "PaymentGateway", "gateway", None, "1", constraint="false"),
    assoc("PaymentResultVerifier", "PaymentGateway", "gateway", None, "1"),
    # infrastructure realizations
    real("InMemoryUserRepository", "UserRepository"),
    real("InMemoryProductRepository", "ProductRepository"),
    real("InMemoryCategoryRepository", "CategoryRepository"),
    real("InMemoryCartRepository", "CartRepository"),
    real("InMemoryOrderRepository", "OrderRepository"),
    real("InMemoryPaymentAttemptRepository", "PaymentAttemptRepository"),
    real("Sha256PasswordHasher", "PasswordHasher"),
    real("SimulatedPaymentGateway", "PaymentGateway"),
]


ROLE = ["CurrentUserProvider", "CustomerAddressBook", "CartReader", "StockRecorder",
        "PurchaseHistory", "OrderPaymentHandler"]
P_role = [p for p in P if any(f'"{r}"' in p.split('[')[0] for r in ROLE)]
P_infra = [p for p in P if p not in P_role]

note = """
    note [shape=note, fontsize=9, style=filled, fillcolor="#FFFFF0", label="Collaborators are private final fields typed by interfaces (shown inline).\\lCurrentUserProvider is used by every service that has a '- currentUser' field;\\lthose usage lines are omitted for readability.\\lRepository, PasswordHasher and PaymentGateway types are in the next view.\\lDefensiveCopies, StockChangeFactory and PasswordPolicy are package-private helpers.\\l"];
"""
E1 = [e for e in E if "InMemory" not in e and "Sha256" not in e and "Simulated" not in e
      and '"PaymentGateway"' not in e]
src = header("services", rankdir="TB", nodesep=0.35, ranksep=0.9)
src += cluster("svc", "package org.example.service", "\n    ".join(S + H) + note,
               color="#3D6FA8", fill="#FAFCFF")
src += cluster("port", "package org.example.service.port  (role interfaces)", "\n    ".join(P_role),
               color="#555555", fill="#FFFFFF")
src += "  " + "\n  ".join(E1) + "\n"
src += """
  { rank=same; AccountService; PasswordRecoveryService; CategoryService; CatalogService; }
  { rank=same; ProductManagementService; OrderManagementService; DefensiveCopies; }
  { rank=same; StockChangeFactory; PasswordPolicy; note; }
  AccountService -> ProductManagementService -> StockChangeFactory [style=invis];
  CatalogService -> DefensiveCopies -> note [style=invis];
  StockChangeFactory -> AuthenticationService [style=invis];
  { rank=same; PaymentService; ReviewService; }
  { rank=same; OrderService; AddressService; AuthenticationService; CartService; InventoryService; PaymentResultVerifier; }
"""
src += "}\n"
render(src, "/home/claude/diagrams/out/class_services", 2.0)


pairs = [("UserRepository", "InMemoryUserRepository"), ("ProductRepository", "InMemoryProductRepository"),
         ("CategoryRepository", "InMemoryCategoryRepository"), ("CartRepository", "InMemoryCartRepository"),
         ("OrderRepository", "InMemoryOrderRepository"), ("PaymentAttemptRepository", "InMemoryPaymentAttemptRepository"),
         ("PasswordHasher", "Sha256PasswordHasher"), ("PaymentGateway", "SimulatedPaymentGateway")]
src = header("infra", rankdir="TB", nodesep=0.45, ranksep=0.55)
src += "  " + "\n  ".join(P_infra + I) + "\n"
for p, i in pairs:
    src += f'  "{p}" -> "{i}" [dir=back, arrowtail=onormal, style=dashed, arrowsize=1.1];\n'
src += """
  { rank=same; UserRepository; ProductRepository; CategoryRepository; CartRepository; }
  { rank=same; InMemoryUserRepository; InMemoryProductRepository; InMemoryCategoryRepository; InMemoryCartRepository; }
  { rank=same; OrderRepository; PaymentAttemptRepository; PasswordHasher; PaymentGateway; }
  { rank=same; InMemoryOrderRepository; InMemoryPaymentAttemptRepository; Sha256PasswordHasher; SimulatedPaymentGateway; }
  InMemoryUserRepository -> OrderRepository [style=invis]; InMemoryCartRepository -> PaymentGateway [style=invis];
  InMemoryProductRepository -> PaymentAttemptRepository [style=invis]; InMemoryCategoryRepository -> PasswordHasher [style=invis];
  legend [shape=note, fontsize=9, style=filled, fillcolor="#FFFFF0", label="White «interface» boxes: package org.example.service.port (owned by the service layer).\\lGrey boxes: package org.example.infrastructure (concrete details, created only in Main).\\lDashed line with hollow triangle = realization (implements).\\l"];
  { rank=same; legend; }
  InMemoryOrderRepository -> legend [style=invis];
"""
src += "}\n"
render(src, "/home/claude/diagrams/out/class_infra", 2.0)
