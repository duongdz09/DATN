/**
 * Utility to convert numeric amount to Vietnamese words (Bằng chữ)
 */

const defaultNumbers = ["không", "một", "hai", "ba", "bốn", "năm", "sáu", "bảy", "tám", "chín"];

function readGroup(group) {
  let read = "";
  const hundred = Math.floor(group / 100);
  const ten = Math.floor((group % 100) / 10);
  const unit = group % 10;

  if (hundred > 0 || ten > 0 || unit > 0) {
    read += defaultNumbers[hundred] + " trăm ";
    if (ten === 0 && unit > 0) {
      read += "lẻ ";
    }
  }

  if (ten > 1) {
    read += defaultNumbers[ten] + " mươi ";
    if (unit === 1) {
      read += "mốt ";
    } else if (unit === 5) {
      read += "lăm ";
    } else if (unit > 0) {
      read += defaultNumbers[unit] + " ";
    }
  } else if (ten === 1) {
    read += "mười ";
    if (unit === 1) {
      read += "một ";
    } else if (unit === 5) {
      read += "lăm ";
    } else if (unit > 0) {
      read += defaultNumbers[unit] + " ";
    }
  } else if (ten === 0 && unit > 0) {
    if (unit === 5 && hundred > 0) {
      read += "năm ";
    } else {
      read += defaultNumbers[unit] + " ";
    }
  }

  return read;
}

export function numberToVietnameseWords(num) {
  if (num === null || num === undefined || isNaN(num) || num === 0) {
    return "Không đồng";
  }

  num = Math.abs(Math.round(num));
  let str = "";
  const unitNames = ["", "nghìn", "triệu", "tỷ", "nghìn tỷ", "triệu tỷ"];
  let groupIndex = 0;

  while (num > 0) {
    const group = num % 1000;
    if (group > 0) {
      const read = readGroup(group);
      str = read + unitNames[groupIndex] + " " + str;
    }
    num = Math.floor(num / 1000);
    groupIndex++;
  }

  str = str.trim();
  if (!str) return "Không đồng";

  // Capitalize first letter
  str = str.charAt(0).toUpperCase() + str.slice(1) + " đồng";
  return str;
}
