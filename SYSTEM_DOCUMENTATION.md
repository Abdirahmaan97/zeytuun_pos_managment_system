# MASHRIICDA POS-KA REESTORAANKA ZEYTUUN (ZEYTUUN RESTAURANT POS)
## FAALADA DHAMMAYSTIRAN EE MASHRIICDA (SYSTEM DOCUMENTATION)

Document-kan waxaa loogu talagalay inuu kaa caawiyo fahamka guud ee nidaamka iyo sidii aad ugu difaaci lahayd mashruucaaga (Project Defense) horteeda macallimiinta ama guddiga imtixaanka.

---

## 1. HORDHAC & QAAB-DHISMEEDKA NIDAAMKA (SYSTEM ARCHITECTURE)

Nidaamkan POS-ka ah ee **Zeytuun Restaurant** waxaa loo dhisay sidii barnaamij maamul dakhli iyo iib oo casri ah. Waxaa lagu qoray afka **Java** (JDK 1.8 compatibility) iyadoo la adeegsanayo **MySQL** oo ah kaydka xogta (Database).

### Qaabka loo dhisay UI-ga (User Interface):
* **100% Programmatic Swing:** Ma adeegsan NetBeans GUI Builder (ma jiraan faylal XML ah). Interface-ka waxaa lagu qoray code nadiif ah oo Java ah.
* **Modern Dark Theme:** Waxaa loo naqshadeeyay qaab Slate Dark ah oo leh Olive Green (Sage) accents, kaasoo indhaha u roon una eg nidaamyada casriga ah ee maanta jira.
* **Responsive Engine:** Waxaa laga saaray fixed bounds (null layouts) waxaana lagu beddelay Layout Managers (sida `GridBagLayout`, `BorderLayout`, iyo `GridLayout`) si uu barnaamijku ula fidsamo shaashad kasta oo la weyneeyo (Maximize).

---

## 2. XOGTA DATABASE-KA & TABLES-KA (DATABASE SCHEMAS)

Kaydka xogta ee barnaamijkan wuxhou ka kooban yahay **5 Tables** oo wada xiriira (Relational Database). Magaca database-ka waa `zeytuun_pos`.

### 1. Table-ka `categories`
Table-kan wuxuu kaydiyaa dhammaan qaybaha cuntooyinka iyo cabitaannada la iibinayo.
* **`id`** (INT, Primary Key, Auto Increment): Aqoonsiga gaarka ah ee qayb kasta.
* **`name`** (VARCHAR, Unique): Magaca qaybta (tusaale: `Mains`, `Drinks`, `Grills`).

### 2. Table-ka `users`
Table-kan wuxuu kaydiyaa macluumaadka dadka isticmaalaya nidaamka (Admin iyo Cashiers).
* **`id`** (INT, Primary Key, Auto Increment): Aqoonsiga isticmaalaha.
* **`fullname`** (VARCHAR): Magaca oo buuxa ee shaqaalaha.
* **`username`** (VARCHAR, Unique): Magaca uu barnaamijka ku galo.
* **`password`** (VARCHAR): Furaha sirta ah.
* **`role`** (VARCHAR): Doorka uu leeyahay shaqaaluhu (`admin` ama `cashier`).

### 3. Table-ka `products`
Table-kan wuxuu kaydiyaa dhammaan cuntooyinka menu-ka yaala.
* **`id`** (INT, Primary Key, Auto Increment): Aqoonsiga cuntada.
* **`name`** (VARCHAR): Magaca cuntada (tusaale: `spaghetti-pasta-salad`).
* **`price`** (DOUBLE): Qiimaha cuntada la kala iibinayo.
* **`category`** (VARCHAR): Qaybta ay cuntadani ka tirsan tay (wuxuu xiriir la leeyahay `categories.name`).
* **`image_path`** (VARCHAR): Wadada u dhexaysa ee sawirka cuntada ee ku kaydsan folder-ka `images/`.

### 4. Table-ka `orders`
Table-kan wuxuu kaydiyaa macluumaadka guud ee biil (invoice/receipt) kasta oo la jaray.
* **`id`** (INT, Primary Key, Auto Increment): Aqoonsiga biilka.
* **`order_no`** (VARCHAR, Unique): Lambarka biilka ee cashier-ku arkayo (tusaale: `REC-1782928620`).
* **`subtotal`** (DOUBLE): Qiimaha biilka ka hor intaan cashuurta lagu darin.
* **`tax`** (DOUBLE): Cashuurta la saaray oo ah 5% ee subtotal-ka.
* **`total_amount`** (DOUBLE): Wadarta guud ee lacagta la bixiyey.
* **`order_date`** (TIMESTAMP): Taariikhda iyo saacadda saxda ah ee biilka la jaray.
* **`cashier_name`** (VARCHAR): Cashier-kii jaray biilkan.

### 5. Table-ka `order_items`
Table-kan wuxuu kaydiyaa faahfaahinta cunto kasta oo ku jirtay biilasha la jaray (xiriir unug/Foreign Key).
* **`id`** (INT, Primary Key, Auto Increment): Aqoonsiga.
* **`order_id`** (INT): Aqoonsiga biilka weyn ee ay ka tirsan tahay (Foreign Key ku xiran `orders.id`).
* **`product_name`** (VARCHAR): Magaca cuntada la iibiyey.
* **`price`** (DOUBLE): Qiimihii hal xabbo oo cuntadaas ah.
* **`qty`** (INT): Inta xabbo ee laga iibsaday cuntadaas.
* **`item_total`** (DOUBLE): Qiimaha guud ee cuntadaas (`price * qty`).

---

## 3. CODE-KA CONNECTION-KA DATABASE-KA (CONNECTION CODE)

Nidaamkan wuxuu isticmaalaa darawalka **MySQL Connector/J (JDBC)** si uu Java ula xiriiriyo MySQL. Code-kan wuxuu ku jiraa gudaha DatabaseHelper.java.

### Code-ka rasmiga ah ee Connection-ka:
```java
private static final String URL_SERVER = "jdbc:mysql://localhost:3306/?useSSL=false&allowPublicKeyRetrieval=true";
private static final String DB_NAME = "zeytuun_pos";
private static final String URL_DB = "jdbc:mysql://localhost:3306/" + DB_NAME + "?useSSL=false&allowPublicKeyRetrieval=true";
private static final String USER = "root";
private static final String PASS = "";

// Waxaa loo isticmaalaa in lagu helo Connection firfircoon
public static Connection getConnection() throws SQLException {
    try {
        Class.forName("com.mysql.jdbc.Driver");
    } catch (ClassNotFoundException e) {
        System.err.println("JDBC Driver not found: " + e.getMessage());
    }
    return DriverManager.getConnection(URL_DB, USER, PASS);
}
```

### Sidee u shaqeeyaa bootstrapping-ka automatic-ga ah?
Marka barnaamijku bilaabmo, wuxuu marka hore ku xirmayaa `URL_SERVER` (isagoon database cayimin) si uu u hubiyo haddii `zeytuun_pos` uu jiro. Haddii kale, wuxuu si otomaatik ah u samaynayaa database-ka iyo tables-ka oo dhan, wuxuuna ku shubayaa (seeding) isticmaalayaasha default-ka ah (Admin/Cashier) iyo cuntooyinka default-ka ah.

---

## 4. QAYBAHA BOGAGGA NIDAAMKA (SYSTEM UI PAGES)

### Bogga Login-ka (LoginUI.java)
* **Amniga Xoogan:** Waa laga saaray qoraalkii default credentials-ka ee hoose si aan qof kale u arkin.
* **Password Toggle Button:** Waxaa la geliyey badhanka isha (👁 / 🙈) kaas oo u oggolaanaya qofka gelaya nidaamka inuu arko password-ka uu qorayo marka uu rabo.

### Bogga Admin Dashboard (AdminDashboard.java)
Admin-ku wuxuu halkan ku maamulaa nidaamka oo dhan isagoo adeegsanaya dhowr Tabs:
1. **Overview Dashboard:**
   * Waxay soo bandhigtaa statistics-ka maanta ee dakhliga (Today's Sales), dalabaadka (Today's Orders), iyo alaabta menu-ka (Total Products).
   * **Sales Chart Panel:** Waxay muujisaa shaxda bar-chart-ka ah ee dakhliga toddobaadkii u dambeeyay. Waxaa lagu sawiray gacanta iyadoo la adeegsanayo Graphics2D (g2.fillRoundRect, g2.drawString, iwb).
2. **Manage Products:** Qaybta lagu maamulo cuntooyinka. Admin-ku wuu ku dari karaa, beddeli karaa ama tiri karaa alaabta. Badhanka Browse wuxuu furayaa JFileChooser kaas oo koobiyaynaya sawirka uu admin-ku soo doortay una soo wareejinaya folder-ka images/.
3. **Manage Categories:** Waxaa lagu maamulaa qaybaha menu-ka (dynamic category CRUD).
4. **Manage Cashiers:** Waxaa lagu diiwaan-geliyaa ama lagu tirtiraa isticmaalayaasha cashier-ka ah.
5. **Sales Report:** Waxay soo saartaa dhamaan dalabaadkii la jaray intii u dhaxaysay laba taariikhood, waxayna isu-geynaysaa dakhliga guud ee maalmahaas.

### Bogga Cashier Terminal (CashierTerminal.java)
Cashier-ku wuxuu halkan uga shaqeeyaa iibinta alaabta:
* **Menu Grid:** Cunto kasta waxay leedahay sawir iyo qiimo. Cashier-ku wuxuu ku shaandhayn karaa cuntooyinka qayb kasta (Categories). Marka cunto la click-gareeyo, waxay ku dhex dhacaysaa gaariga (cart).
* **Order Cart Table:** Miiska alaabta ku dhex jirta gaariga, cashier-ku wuxuu ku badin karaa ama ku yarayn karaa tirada alaabta badhamada +, -, iyo Remove.
* **Checkout & Receipt:** Marka uu riixo Pay & Print Receipt, barnaamijku wuxuu dalabka ku kaydinayaa database-ka, wuxuuna soo saarayaa shaashad yar oo muujinaysa receipt-ka daabacmi kara ee habaysan.

---

## 5. TILMAAMAHA DIFAACA MASHRUUCA (PROJECT DEFENSE TIPS)

Marka laguu yeero si aad u difaacdo mashruucaaga, diiradda saar qodobadan farsamo ee muhiimka ah:
1. **Model-View-Controller (MVC) and Object-Oriented Programming (OOP):** 
   U sheeg inaad mashruuca u habaysay qaab habaysan oo OOP ah, halkaas oo DatabaseHelper.java ay tahay qaybta xogta maamusha (Data Layer), halka bogagga kale ay yihiin Interface Layer (View).
2. **Auto-seeding & File I/O:** 
   Sharax in barnaamijku leeyahay awood uu ku abuuro sawirada mock-ga ah iyo folder-ka images/ iyo database-ka haddii la waayo, taasoo ka dhigaysa mid si fudud loogu shubi karo (install) kumbuyuutar kasta.
3. **Programmatic Swing UI Design:** 
   U sheeg inaad code-ka ui-ga ku qortay gacanta adigoo isticmaalaya standard layout managers si uu u noqdo mid responsive ah oo ka fiican UI Builder-ka caadiga ah.
4. **Custom 2D Painting:** 
   Shaxda dakhliga (Sales Chart) ma ahan maktabad dibadda laga keenay (sida JFreeChart), laakiin waa code aad adigu ku qortay Graphics2D oo si direct ah ugu dul sawiraya panel-ka, taas oo muujinaysa aqoon sare oo dhinaca Java Swing ah.
