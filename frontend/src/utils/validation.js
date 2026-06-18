export function validateName(name) {
  if (!name || name.length < 20 || name.length > 60) {
    return 'Name must be between 20 and 60 characters';
  }
  return '';
}

export function validateEmail(email) {
  const emailRegex = /^[^\s@]+@[^\s@]+\.[^\s@]+$/;
  if (!email || !emailRegex.test(email)) {
    return 'Please enter a valid email address';
  }
  return '';
}

export function validateAddress(address) {
  if (!address || address.length > 400) {
    return 'Address is required and must not exceed 400 characters';
  }
  return '';
}

export function validatePassword(password) {
  const passwordRegex = /^(?=.*[A-Z])(?=.*[!@#$%^&*(),.?":{}|<>]).{8,16}$/;
  if (!password || !passwordRegex.test(password)) {
    return 'Password must be 8-16 characters, with at least one uppercase letter and one special character';
  }
  return '';
}

export function validateStoreName(name) {
  if (!name || name.length < 1 || name.length > 60) {
    return 'Store name must not exceed 60 characters';
  }
  return '';
}
