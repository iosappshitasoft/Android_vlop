<?php
/**
 * WhatsApp / iOS share preview for profile links.
 *
 * nginx (BEFORE the SPA try_files / index.html fallback):
 *
 *   location = /og-profile.php {
 *       include snippets/fastcgi-php.conf;
 *       fastcgi_pass unix:/run/php/php8.1-fpm.sock;
 *   }
 *   location ^~ /shareprofile {
 *       rewrite ^/shareprofile/?$ /shareprofile.php last;
 *       rewrite ^/shareprofile/([^/]+)/?$ /shareprofile.php?id=$1 last;
 *       include snippets/fastcgi-php.conf;
 *       fastcgi_pass unix:/run/php/php8.1-fpm.sock;
 *   }
 */
header('Content-Type: text/html; charset=utf-8');

$id = isset($_GET['id']) ? preg_replace('/[^a-zA-Z0-9_-]/', '', $_GET['id']) : '';
if ($id === '' && !empty($_SERVER['REQUEST_URI'])) {
    if (preg_match('#/shareprofile/([a-zA-Z0-9_-]+)#', $_SERVER['REQUEST_URI'], $m)) {
        $id = $m[1];
    }
}

$appName = 'الهوى نجد';
$name = isset($_GET['n']) ? trim($_GET['n']) : '';
$imgParam = isset($_GET['img']) ? trim($_GET['img']) : '';
$url = 'https://alhawanajd.com/shareprofile/' . $id;

if ($id !== '' && ($name === '')) {
    $payload = json_encode(array('user_id' => $id, 'profile_id' => $id));
    $apis = array(
        'https://dev.alhawanajd.com/api/accounts/profile',
        'https://service.alhawanajd.com/api/accounts/profile'
    );
    foreach ($apis as $api) {
        $ch = curl_init($api);
        curl_setopt($ch, CURLOPT_RETURNTRANSFER, true);
        curl_setopt($ch, CURLOPT_POST, true);
        curl_setopt($ch, CURLOPT_HTTPHEADER, array('Content-Type: application/json'));
        curl_setopt($ch, CURLOPT_POSTFIELDS, $payload);
        curl_setopt($ch, CURLOPT_TIMEOUT, 8);
        $raw = curl_exec($ch);
        curl_close($ch);
        $data = json_decode($raw, true);
        if (is_array($data) && isset($data['status']) && ($data['status'] === 'true' || $data['status'] === true)) {
            if ($name === '' && !empty($data['name'])) {
                $name = $data['name'];
            } elseif ($name === '' && !empty($data['user_name'])) {
                $name = $data['user_name'];
            }
            if ($imgParam === '' && !empty($data['user_image'])) {
                $imgParam = $data['user_image'];
            }
            if (!empty($data['share_profile_link'])) {
                $url = $data['share_profile_link'];
            }
            break;
        }
    }
}

if ($name === '') {
    $name = $appName;
}
$title = (strpos($name, '·') !== false) ? $name : ($name . ' · ' . $appName);

$image = 'https://alhawanajd.com/og-profile.php?id=' . rawurlencode($id);
if ($imgParam !== '') {
    $image .= '&img=' . rawurlencode($imgParam);
}

$nameEsc = htmlspecialchars($name, ENT_QUOTES, 'UTF-8');
$titleEsc = htmlspecialchars($title, ENT_QUOTES, 'UTF-8');
$imageEsc = htmlspecialchars($image, ENT_QUOTES, 'UTF-8');
$urlEsc = htmlspecialchars($url, ENT_QUOTES, 'UTF-8');
$appEsc = htmlspecialchars($appName, ENT_QUOTES, 'UTF-8');
$idEsc = htmlspecialchars($id, ENT_QUOTES, 'UTF-8');
?>
<!DOCTYPE html>
<html lang="ar">
<head>
    <meta charset="utf-8" />
    <title><?php echo $titleEsc; ?></title>
    <meta property="og:type" content="profile" />
    <meta property="og:site_name" content="<?php echo $appEsc; ?>" />
    <meta property="og:title" content="<?php echo $titleEsc; ?>" />
    <meta property="og:description" content="<?php echo $appEsc; ?>" />
    <meta property="og:image" content="<?php echo $imageEsc; ?>" />
    <meta property="og:image:secure_url" content="<?php echo $imageEsc; ?>" />
    <meta property="og:image:type" content="image/jpeg" />
    <meta property="og:image:width" content="1080" />
    <meta property="og:image:height" content="1350" />
    <meta property="og:url" content="<?php echo $urlEsc; ?>" />
    <meta name="twitter:card" content="summary_large_image" />
    <meta name="twitter:title" content="<?php echo $titleEsc; ?>" />
    <meta name="twitter:description" content="<?php echo $appEsc; ?>" />
    <meta name="twitter:image" content="<?php echo $imageEsc; ?>" />
</head>
<body>
    <p><?php echo $titleEsc; ?></p>
    <p><a href="<?php echo $urlEsc; ?>">alhawanajd.com</a></p>
    <script>
        (function () {
            var ua = navigator.userAgent || '';
            if (/WhatsApp|facebookexternalhit|Twitterbot|Slackbot|Telegram|LinkedInBot|Discordbot/i.test(ua)) {
                return;
            }
            var id = <?php echo json_encode($idEsc); ?>;
            if (!id) return;
            window.location.replace(
                'intent://alhawanajd.com/shareprofile/' + encodeURIComponent(id) +
                '#Intent;scheme=https;package=com.app.alhawanajd;end'
            );
        })();
    </script>
</body>
</html>
