<?php
$id = isset($_GET['id']) ? preg_replace('/[^a-zA-Z0-9_-]/', '', $_GET['id']) : '';
$imgParam = isset($_GET['img']) ? trim($_GET['img']) : '';
$fallback = __DIR__ . '/assets/images/alhawanajd-192.png';
$imageUrl = '';

function og_allowed_image($url) {
    if ($url === '' || !preg_match('#^https://#i', $url)) {
        return false;
    }
    $host = parse_url($url, PHP_URL_HOST);
    if ($host === false || $host === null) {
        return false;
    }
    $host = strtolower($host);
    $ok = array('alhawanajd.com', 'www.alhawanajd.com', 'dev.alhawanajd.com', 'service.alhawanajd.com');
    foreach ($ok as $allowed) {
        if ($host === $allowed) {
            return true;
        }
    }
    return substr($host, -14) === 'cloudfront.net'
        || substr($host, -14) === 'amazonaws.com';
}

if (og_allowed_image($imgParam)) {
    $imageUrl = $imgParam;
}

if ($imageUrl === '' && $id !== '') {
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
        if (is_array($data) && isset($data['status']) && ($data['status'] === 'true' || $data['status'] === true)
            && !empty($data['user_image']) && og_allowed_image($data['user_image'])) {
            $imageUrl = $data['user_image'];
            break;
        }
    }
}

$bytes = '';
if ($imageUrl !== '') {
    $ch = curl_init($imageUrl);
    curl_setopt($ch, CURLOPT_RETURNTRANSFER, true);
    curl_setopt($ch, CURLOPT_FOLLOWLOCATION, true);
    curl_setopt($ch, CURLOPT_TIMEOUT, 12);
    curl_setopt($ch, CURLOPT_USERAGENT, 'Mozilla/5.0');
    $bytes = curl_exec($ch);
    curl_close($ch);
}

if ($bytes === false || strlen($bytes) < 100) {
    $bytes = '';
    if (is_file($fallback)) {
        $bytes = file_get_contents($fallback);
    }
}

$jpeg = '';
if ($bytes !== '' && function_exists('imagecreatefromstring')) {
    $src = @imagecreatefromstring($bytes);
    if ($src !== false) {
        $sw = imagesx($src);
        $sh = imagesy($src);
        $w = 1080;
        $h = 1350;
        $dst = imagecreatetruecolor($w, $h);
        $bg = imagecolorallocate($dst, 26, 16, 40);
        imagefilledrectangle($dst, 0, 0, $w, $h, $bg);
        if ($sw > 0 && $sh > 0) {
            $scale = max($w / $sw, $h / $sh);
            $nw = (int) round($sw * $scale);
            $nh = (int) round($sh * $scale);
            $x = (int) (($w - $nw) / 2);
            $y = (int) (($h - $nh) / 2);
            imagecopyresampled($dst, $src, $x, $y, 0, 0, $nw, $nh, $sw, $sh);
        }
        ob_start();
        imagejpeg($dst, null, 90);
        $jpeg = ob_get_clean();
        imagedestroy($src);
        imagedestroy($dst);
    }
}

header('Cache-Control: public, max-age=3600');
if ($jpeg !== '') {
    header('Content-Type: image/jpeg');
    echo $jpeg;
    exit;
}

header('Content-Type: image/jpeg');
if ($bytes !== '') {
    echo $bytes;
}
