#![no_std]

// JNI supplies at most 48 ASCII bytes and space for 192 UTF-16 units.
// A single consonant emits at most a halant and a three-unit conjunct.
#[no_mangle]
pub unsafe extern "C" fn amit_basic(input: *const u8, len: usize, output: *mut u16) -> usize {
    if len > 48 {
        return 193;
    }
    let mut s = core::slice::from_raw_parts(input, len);
    let mut n = 0;
    let mut emit = |c: char| {
        output.add(n).write(c as u16);
        n += 1;
    };
    let mut consonant = false;
    while let Some((&first, rest)) = s.split_first() {
        if let [b'r', b'r', b'i', tail @ ..] = s {
            emit(if consonant { 'ृ' } else { 'ऋ' });
            consonant = false;
            s = tail;
            continue;
        }
        if let [b'k', b's', b'h', tail @ ..] | [b'g', b'y', tail @ ..] = s {
            if consonant {
                emit('्');
            }
            emit(if first == b'k' { 'क' } else { 'ज' });
            emit('्');
            emit(if first == b'k' { 'ष' } else { 'ञ' });
            consonant = true;
            s = tail;
            continue;
        }
        s = rest;
        if !first.is_ascii_lowercase() {
            emit(if first.is_ascii_digit() {
                char::from_u32(0x966 + (first - b'0') as u32).unwrap_or('०')
            } else {
                first as char
            });
            consonant = false;
            continue;
        }
        let mut sound = "अबचदएफगहइजकलमनओपकरसतउववकयज"
            .chars()
            .nth((first - b'a') as usize)
            .unwrap_or(' ');
        if let Some((&next, tail)) = rest.split_first() {
            let pair = match &[first, next] {
                b"kh" => 'ख',
                b"gh" => 'घ',
                b"ch" => 'छ',
                b"jh" => 'झ',
                b"th" => 'थ',
                b"dh" => 'ध',
                b"ph" => 'फ',
                b"bh" => 'भ',
                b"sh" => 'श',
                b"aa" => 'आ',
                b"ee" | b"ii" => 'ई',
                b"oo" | b"uu" => 'ऊ',
                b"ai" => 'ऐ',
                b"au" => 'औ',
                _ => ' ',
            };
            if pair != ' ' {
                sound = pair;
                s = tail;
            }
        }
        let mark = match sound {
            'अ' | 'आ' => 'ा',
            'इ' => 'ि',
            'ई' => 'ी',
            'उ' => 'ु',
            'ऊ' => 'ू',
            'ए' => 'े',
            'ऐ' => 'ै',
            'ओ' => 'ो',
            'औ' => 'ौ',
            _ => ' ',
        };
        if consonant && mark == ' ' {
            emit('्');
        }
        emit(if consonant && mark != ' ' {
            mark
        } else {
            sound
        });
        consonant = mark == ' ';
    }
    n
}
