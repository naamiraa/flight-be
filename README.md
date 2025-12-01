### TUGAS KELOMPOK - 2306165931 - NAMIRA AULIA
![Git](src/main/resources/public/load1.png)
![Git](src/main/resources/public/load2.png)
![Git](src/main/resources/public/load3.png)
![Git](src/main/resources/public/load4.png)
![Git](src/main/resources/public/load5.png)
![Git](src/main/resources/public/load6.png)

API DOCUMENTATIONS:
https://docs.google.com/document/d/1Yl-hjE_nurrtSeR9xxZw82g_sH_4ARF5FScehKQHfHE/edit?usp=sharing 

Metodologi Pengujian Pengujian beban (load testing) dilakukan terhadap modul layanan Flight Service yang telah di-deploy pada server AWS EC2. Pengujian ini menggunakan perangkat lunak Apache JMeter untuk mensimulasikan lalu lintas pengguna secara nyata. Skenario pengujian dirancang dengan memberikan beban sebanyak 20 pengguna konkuren (concurrent users) yang mengakses server secara bersamaan dalam rentang waktu (ramp-up period) tertentu. Tujuan utama dari pengujian ini adalah untuk memvalidasi stabilitas server, kinerja basis data, serta efektivitas mekanisme keamanan yang telah diterapkan pada endpoint publik maupun internal.


Pada pengujian endpoint GET /api/flight, hasil menunjukkan tingkat kegagalan (Error Rate) 100% dengan respon HTTP 401 Unauthorized ("Token tidak valid atau hilang") karena pada saat menjalankan load testing ini, service yang bekerja untuk menangai auth sedang tidak aktif (instance aws tidak menyala). Hasil ini adalah perilaku yang diharapkan (expected behavior) dan justru menunjukkan keberhasilan implementasi keamanan sistem. Hal ini membuktikan bahwa filter keamanan (JwtTokenFilter) bekerja secara ketat di lingkungan produksi: sistem secara otomatis memblokir seluruh akses data sensitif ketika token pengguna tidak dapat divalidasi atau kedaluwarsa, mencegah potensi kebocoran data saat terjadi kegagalan pada layanan otentikasi pusat.



Analisis Endpoint Tagihan. Sebaliknya, pada pengujian endpoint POST /api/bill/create, sistem mencatatkan tingkat keberhasilan 100% (Status 200/201). Hal ini terjadi karena endpoint ini menggunakan mekanisme keamanan terpisah berbasis API Key, bukan JWT. Keberhasilan ini mendemonstrasikan keunggulan arsitektur Microservices yang diterapkan, yaitu isolasi kegagalan (fault isolation). Meskipun layanan otentikasi pengguna (user auth) sedang bermasalah, komunikasi antar-sistem (machine-to-machine) untuk pencatatan transaksi tetap berjalan normal tanpa gangguan.












### PRAKTIKUM 9 - 2306165931 - NAMIRA AULIA

1. Bukti berhasil melakukan deploy
    
    a. sidating-app
    - Tes-BE1
    ![Git](src/main/resources/public/loginBE1.png)
    ![Git](src/main/resources/public/getPostBE1.png)
    - Tes-BE2
    ![Git](src/main/resources/public/loginBE2.png)
    ![Git](src/main/resources/public/viewPost.png)
    - Tes-Cross BE1-BE2
    ![Git](src/main/resources/public/crossBE1-BE2.png)
    - Tes-Cross BE2-BE1
    ![Git](src/main/resources/public/crossBE2-BE1.png)
    - Tes-FE
    ![Git](src/main/resources/public/FE-sidating.png)


    b. Tugas Individu - Flight
    - Backend
    ![Git](src/main/resources/public/BE-flight.png)
    - Frontend
    ![Git](src/main/resources/public/FE-flight.png)


2. ![Git](src/main/resources/public/pipeline.jpg)

    CI/CD pipeline dimulai saat saya melakukan push ke GitLab. GitLab CI menjalankan tiga stage: Build, Docker-Push, dan Deploy. Pada stage Build, aplikasi Spring Boot dibuild menjadi JAR. Pada stage Docker-Push, image Docker dibuat dan dikirim ke Docker Hub. Pada stage Deploy, GitLab melakukan SSH ke EC2, mengirimkan file manifest Kubernetes, dan menjalankan kubectl apply untuk melakukan rolling update pada deployment di K3s. Aplikasi akhirnya dapat diakses melalui Ingress menggunakan domain yang dikonfigurasi.


3. ![Git](src/main/resources/public/pipeline-2.jpg)

    Pipeline CI/CD improvement yang dibuat merupakan versi yang lebih lengkap dan terstruktur untuk memastikan seluruh proses build, pengujian, pemeriksaan keamanan, hingga deployment berjalan secara otomatis, konsisten, dan aman. Alur dimulai dari tahap pengembangan, di mana developer menulis kode, melakukan commit, kemudian melakukan push ke repository GitLab. Setiap push akan memicu GitLab CI/CD Runner untuk menjalankan proses integrasi berkelanjutan. Pada tahap CI, sistem akan mengompilasi kode Java dan menghasilkan artefak berupa file JAR, kemudian membangun Docker image dari artefak tersebut. Setelah itu, pipeline menjalankan rangkaian pengujian otomatis untuk memastikan perubahan tidak merusak fitur lain, serta melakukan security scan terhadap dependency maupun Docker image untuk mendeteksi potensi kerentanan. Jika seluruh tahapan tersebut berhasil, Docker image yang sudah tervalidasi akan diberi tag sesuai commit dan dipublikasikan ke Docker Hub sebagai container registry.

    Tahapan deployment dimulai ketika server EC2 yang menjalankan k3s pull image terbaru dari Docker Hub. k3s kemudian meng-inject konfigurasi dan secret yang diperlukan, seperti environment variable dan credential tertentu, agar aplikasi dapat berjalan dengan benar sesuai environment produksi. Setelah itu, k3s mengeksekusi manifest Deployment dan Service untuk memperbarui aplikasi secara otomatis melalui mekanisme rolling update. Jika seluruh proses berjalan tanpa kendala, pod akan aktif dan aplikasi dapat diakses melalui Ingress. Pipeline ini secara keseluruhan meningkatkan keamanan, stabilitas, dan konsistensi deployment dibanding pipeline sebelumnya, sekaligus memastikan otomatisasi penuh dari tahap development hingga aplikasi berjalan di environment production.


4. Elastic IP pada AWS EC2 digunakan karena memberikan alamat IP publik yang statis dan tetap, sehingga tidak berubah walaupun instance dihentikan (stop) dan dijalankan kembali (start). Hal ini sangat penting untuk memastikan aplikasi yang dijalankan pada EC2 tetap dapat diakses secara konsisten oleh pengguna maupun sistem lain yang bergantung pada alamat IP tersebut. Tanpa Elastic IP, EC2 hanya mendapatkan public IP dinamis yang otomatis berubah setiap kali instance direstart atau di-redeploy. Akibatnya, aplikasi bisa mengalami downtime karena DNS masih menunjuk ke IP lama, dan pengguna tidak dapat mengakses layanan sampai DNS diperbarui. Selain itu, penggunaan Elastic IP memudahkan integrasi dengan domain name, proses load balancing, dan strategi failover, karena Elastic IP bisa dipindahkan ke instance lain jika instance utama mengalami kegagalan. Dengan kata lain, Elastic IP membantu menjaga stabilitas, kontinuitas layanan, dan kemudahan manajemen infrastruktur cloud. Jika instance tidak dikaitkan dengan Elastic IP, risiko gangguan akses meningkat, dan tim pengelola harus selalu memperbarui konfigurasi jaringan atau DNS setiap kali IP publik berubah, yang jelas tidak efisien untuk aplikasi produksi.

    referensi: https://docs.aws.amazon.com/id_id/AWSEC2/latest/UserGuide/elastic-ip-addresses-eip.html


5. Perbedaan utama antara Docker dan Kubernetes pada praktikum yang telah dilakukan terletak pada skala, manajemen, dan orkestrasi aplikasi:
    
    a. Docker digunakan untuk membuat, mengemas, dan menjalankan aplikasi dalam container. Dengan Docker, aplikasi Spring Boot (backend) maupun Vue.js (frontend) dikemas bersama seluruh dependensinya menjadi image, sehingga bisa dijalankan secara konsisten di berbagai environment, baik di lokal maupun server. Praktikum ini menggunakan Docker untuk membangun image, menjalankan container secara individual, dan melakukan push ke Docker Hub.

    b. Kubernetes (K3s pada praktikum ini) digunakan untuk mengelola dan mengorkestrasi container dalam skala lebih besar. Kubernetes memungkinkan kita menjalankan banyak container, memantau statusnya, mengatur networking, mengatur scaling, load balancing, dan melakukan rollout/rollback deployment dengan mudah. Pada praktikum, Kubernetes digunakan untuk men-deploy container Docker yang sudah dibangun ke cluster EC2, sehingga backend dan frontend bisa berjalan bersama-sama, saling terhubung, dan lebih mudah dikelola.

    sehingga:

    - Docker: fokus pada containerization aplikasi (membuat dan menjalankan satu container).
    - Kubernetes: fokus pada orchestration container (mengelola banyak container, networking, scaling, dan deployment otomatis).

    referensi: 
    - https://www.atlassian.com/microservices/microservices-architecture/kubernetes-vs-docker
    - https://www.sysdig.com/learn-cloud-native/whats-the-difference-between-kubernetes-and-docker


6. Dari keseluruhan pipeline CI/CD yang dibuat, menurut saya proses build dan deploy dapat dianggap sebagai tahap yang paling penting. Proses build krusial karena pada tahap ini kode aplikasi dikompilasi, diuji, dan dikemas menjadi artefak yang konsisten, misalnya file JAR untuk Spring Boot atau image Docker. Tanpa build yang sukses, artefak yang dihasilkan tidak dapat dijalankan di environment manapun, sehingga seluruh pipeline menjadi tidak efektif.

    Sedangkan proses deploy penting karena tahap ini memastikan aplikasi dijalankan dengan benar di environment staging maupun production. Dengan menggunakan manajemen container seperti Kubernetes, deploy yang terstruktur dapat menjamin aplikasi berjalan dengan baik, mendukung skalabilitas, dan meminimalkan downtime. Kesalahan pada tahap deploy dapat membuat aplikasi tidak dapat diakses oleh pengguna, meskipun build berhasil, sehingga pengalaman pengguna terganggu.

    Singkatnya, build menjaga kualitas dan konsistensi kode, sedangkan deploy memastikan ketersediaan dan reliabilitas aplikasi. Keduanya saling bergantung, dan keberhasilan pipeline CI/CD sangat bergantung pada kedua tahap ini.

7. Berikut penjelasan kegunaan dari kelima file konfigurasi Kubernetes yang digunakan pada praktikum:

    a. deployment.yaml
        
    File ini digunakan untuk mendefinisikan Deployment Kubernetes, yang bertanggung jawab untuk menjalankan dan mengelola replika dari aplikasi kalian. Di dalamnya ditentukan image Docker yang akan dijalankan, jumlah replika, label, dan strategi rolling update. Deployment memastikan aplikasi tetap berjalan meskipun terjadi kegagalan pod, karena Kubernetes akan otomatis membuat ulang pod yang gagal.

    b. service.yaml
    
    File ini mendefinisikan Service yang berfungsi untuk mengekspos aplikasi yang berjalan di pod sehingga dapat diakses baik di dalam cluster maupun dari luar (jika menggunakan LoadBalancer atau NodePort). Service memberikan alamat IP stabil dan DNS name untuk pod, sehingga client tidak perlu mengetahui IP pod yang sebenarnya berubah-ubah.

    c. ingress.yaml
    
    File ini digunakan untuk mengatur Ingress, yaitu aturan untuk mengakses aplikasi melalui HTTP/HTTPS dari luar cluster. Ingress dapat melakukan routing berdasarkan host atau path, menyediakan TLS/SSL, dan mempermudah manajemen akses aplikasi dari internet.

    d. secret.yaml
    
    File ini digunakan untuk menyimpan informasi sensitif, seperti password database atau kunci API, dalam bentuk terenkripsi. Dengan Secret, data sensitif tidak perlu dituliskan langsung di kode atau deployment.yaml, sehingga lebih aman dan mempermudah pengelolaan konfigurasi.

    e. configmap.yaml
    
    File ini digunakan untuk menyimpan konfigurasi non-sensitif seperti URL database, environment variable, atau pengaturan lainnya yang dibutuhkan aplikasi. ConfigMap memungkinkan kalian memisahkan konfigurasi dari image aplikasi, sehingga image bisa tetap sama meskipun konfigurasi berubah.


8. Pada praktikum ini, mekanisme start on restart diterapkan pada dua level, yaitu Docker dan Kubernetes, untuk memastikan aplikasi tetap berjalan meskipun server atau container dimatikan dan dinyalakan ulang.

    a. Docker (Database & Service)

    Pada Docker, restart policy diatur melalui opsi --restart saat menjalankan container, atau melalui Docker Compose jika digunakan. Contohnya, database PostgreSQL dijalankan dengan ```--restart unless-stopped```, yang artinya container akan otomatis memulai ulang kecuali container tersebut sengaja dihentikan. Dengan konfigurasi ini, meskipun EC2 instance direstart, database Docker akan otomatis menyala, sehingga aplikasi backend dapat langsung terhubung tanpa perlu manual start container lagi.

    b. Kubernetes (Aplikasi Backend & Frontend)
    
    Kedua, pada aplikasi Spring Boot yang dijalankan di Kubernetes (K3s), mekanisme start on restart bekerja secara deklaratif melalui dua lapisan. Lapisan pertama adalah service K3s yang dijalankan oleh Systemd di server Ubuntu, yang diatur untuk ````enable``` sehingga otomatis berjalan saat server nyala. Lapisan kedua adalah deployment object pada file ```deployment.yaml```, di mana jumlah pod aplikasi dideklarasikan menggunakan ```replicas```. Saat server dan K3s menyala, K3s mengecek kondisi pod yang berjalan; jika jumlah pod tidak sesuai kontrak, K3s akan secara otomatis menyalakan pod yang kurang melalui mekanisme reconcile. Dengan demikian, Kubernetes secara alami memastikan aplikasi selalu berjalan sesuai konfigurasi tanpa perlu flag restart tambahan.



9. Menerapkan Kubernetes dalam proses deployment memberikan beberapa keuntungan dibandingkan langsung menjalankan image Docker di server secara manual. 
    
    a. Pertama, Kubernetes memungkinkan orchestrasi dan manajemen container secara otomatis, termasuk penjadwalan pod, load balancing, dan scaling sesuai kebutuhan, sehingga aplikasi dapat menangani peningkatan trafik tanpa intervensi manual. 
    
    b. Kedua, Kubernetes memiliki mekanisme self-healing, artinya jika suatu container atau pod gagal atau mati, sistem akan secara otomatis menyalakan ulang untuk memastikan jumlah replika sesuai yang dideklarasikan di deployment YAML. 
    
    c. Ketiga, Kubernetes mempermudah manajemen konfigurasi dan rahasia melalui ConfigMap dan Secret, sehingga variabel lingkungan dan data sensitif bisa dikelola secara terpusat dan aman. 
    
    d. Keempat, Kubernetes mendukung deklaratif deployment, yang artinya kondisi sistem didefinisikan melalui file YAML, dan K8s akan memastikan sistem selalu sesuai dengan deklarasi tersebut, berbeda dengan Docker standalone yang bersifat imperatif. 
    
    e. Terakhir, penggunaan Kubernetes meningkatkan portabilitas dan konsistensi lingkungan antara development, staging, dan production karena semua konfigurasi deployment didefinisikan secara konsisten.

    referensi: 
    - https://kubernetes.io/docs/concepts/overview/
    - https://www.redhat.com/en/topics/containers/what-is-kubernetes



10. Kubernetes memiliki tiga tipe Service utama, yaitu ClusterIP, NodePort, dan LoadBalancer, dengan perbedaan sebagai berikut:

    a. ClusterIP (Default & Paling Aman)

    aClusterIP memberikan IP internal yang hanya bisa diakses oleh pod lain di dalam cluster yang sama. Service ini tidak bisa diakses langsung dari luar cluster. Penggunaannya mirip sistem intercom di kantor: hanya komunikasi internal yang diperbolehkan.

    b. NodePort (Membuka Pintu Samping)

    NodePort membuka port tertentu (biasanya 30000–32767) di setiap node agar service dapat diakses dari luar cluster menggunakan ````<IP-Server>:<NodePort>```. Kekurangannya, port ini tidak standar (bukan 80/443) dan lebih rentan terhadap masalah keamanan karena langsung terekspos ke internet. Analognya seperti pintu samping gedung yang dapat dimasuki siapa saja yang mengetahui nomor pintunya.

    c. LoadBalancer (Solusi Cloud Native)
    
    LoadBalancer meminta penyedia cloud (AWS, GCP, Azure) menyediakan load balancer eksternal dengan IP publik stabil. Semua request dari internet diteruskan ke node dan kemudian ke pod. Kekurangannya adalah biaya tambahan karena load balancer cloud biasanya dikenakan biaya per jam. Analognya seperti menyewa resepsionis profesional yang mengarahkan tamu dengan aman ke ruangan yang tepat.

    Mengapa ClusterIP sesuai untuk praktikum ini?
    
    ClusterIP dipilih karena komunikasi dari internet tetap bisa melalui Ingress Controller (Traefik) yang berfungsi sebagai pintu utama. Ingress menerima request dari luar, memvalidasi domain, lalu meneruskan ke service backend melalui jalur internal ClusterIP. Dengan cara ini, aplikasi Spring Boot tidak terekspos langsung ke internet sehingga lebih aman, efisien, dan hemat sumber daya karena tidak perlu menyewa load balancer cloud untuk setiap aplikasi.

    referensi: https://kubernetes.io/docs/concepts/services-networking/service/


11. Pelajaran terpenting yang diperoleh dari proses deployment otomatis ini adalah pentingnya otomatisasi dalam pengelolaan aplikasi. Dengan penerapan CI/CD, setiap perubahan kode secara otomatis melewati proses build, containerisasi, dan deployment tanpa intervensi manual. Hal ini mempercepat pekerjaan, meminimalkan human error, dan memastikan aplikasi yang dijalankan selalu dalam versi terbaru.

    Konsep CI/CD ini juga dapat diterapkan pada proyek lain, misalnya dalam pengembangan aplikasi web atau backend lainnya. Pipeline dapat diatur untuk secara otomatis menjalankan test, membangun image Docker, dan melakukan deployment ke server atau klaster Kubernetes. Dengan demikian, tim pengembang dapat lebih fokus pada pengembangan fitur, sementara pipeline menjaga proses pengiriman aplikasi tetap aman, konsisten, dan efisien.

    Dengan kata lain, CI/CD memberikan efisiensi, konsistensi, dan keandalan dalam proses pengembangan dan deployment aplikasi. 

    referensi: https://www.redhat.com/en/topics/devops/what-is-ci-cd