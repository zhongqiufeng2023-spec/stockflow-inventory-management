export const INITIAL_PRODUCTS_STORE = [
  { id: 1, name: 'Smart Bulb A19', category: 'Electronics', supplier: 'Acme Lighting Co.', price: 12.49 },
  { id: 2, name: 'Wi-Fi Plug Mini', category: 'Electronics', supplier: 'Nexa Home', price: 16.99 },
  { id: 3, name: 'Cotton Bath Towel', category: 'Home & Living', supplier: 'SoftNest', price: 8.50 },
  { id: 4, name: 'Arabica Coffee Beans 500g', category: 'Grocery', supplier: 'Sunrise Roasters', price: 14.95 },
  { id: 5, name: 'Robot Vacuum V1', category: 'Electronics', supplier: 'CleanBot Inc.', price: 199.00 },
  { id: 6, name: 'Chef Knife 8"', category: 'Kitchen', supplier: 'EdgeCraft', price: 29.90 },
  { id: 7, name: 'Cat Litter 10kg', category: 'Pet Supplies', supplier: 'Paws & Claws', price: 17.99 },
  { id: 8, name: 'A4 Notebook 200 Sheets', category: 'Stationery', supplier: 'PaperPoint', price: 3.20 },
  { id: 9, name: 'Shampoo 500ml', category: 'Beauty', supplier: 'FreshGlow', price: 6.80 },
  { id: 10, name: 'Yoga Mat 6mm', category: 'Sports', supplier: 'FlexFit', price: 21.50 },
  { id: 11, name: 'Building Blocks Set', category: 'Toys', supplier: 'FunBricks', price: 24.99 },
  { id: 12, name: 'HDMI Cable 2m', category: 'Hardware', supplier: 'WireWorks', price: 5.49 },
];

const STORAGE_KEY = 'products-store';

export function getProductsStore() {
  try {
    const raw = localStorage.getItem(STORAGE_KEY);
    return raw ? JSON.parse(raw) : INITIAL_PRODUCTS_STORE;
  } catch {
    return INITIAL_PRODUCTS_STORE;
  }
}

export function setProductsStore(products) {
  localStorage.setItem(STORAGE_KEY, JSON.stringify(products));
}

export async function getMany({ paginationModel, filterModel, sortModel }) {
  const store = getProductsStore();
  let rows = store.slice();

  if (filterModel?.items?.length) {
    for (const { field, value, operator } of filterModel.items) {
      if (!field || value == null || value === '') continue;

      rows = rows.filter((row) => {
        const v = row[field];
        const sV = String(v ?? '').toLowerCase();
        const sQ = String(value).toLowerCase();
        switch (operator) {
          case 'contains': return sV.includes(sQ);
          case 'equals': return v === value;
          case 'startsWith': return sV.startsWith(sQ);
          case 'endsWith': return sV.endsWith(sQ);
          case '>': return v > value;
          case '<': return v < value;
          default: return true;
        }
      });
    }
  }

  if (filterModel?.quickFilterValues?.length) {
    const terms = filterModel.quickFilterValues
      .map((t) => String(t).trim().toLowerCase())
      .filter(Boolean);
    if (terms.length) {
      rows = rows.filter((row) => {
        const hay = Object.values(row).join(' ').toLowerCase();
        return terms.every((t) => hay.includes(t));
      });
    }
  }

  if (sortModel?.length) {
    rows.sort((a, b) => {
      for (const { field, sort } of sortModel) {
        if (a[field] < b[field]) return sort === 'asc' ? -1 : 1;
        if (a[field] > b[field]) return sort === 'asc' ? 1 : -1;
      }
      return 0;
    });
  }

  const page = paginationModel?.page ?? 0;
  const pageSize = paginationModel?.pageSize ?? 10;
  const start = page * pageSize;
  const end = start + pageSize;

  return { items: rows.slice(start, end), itemCount: rows.length };
}

export async function getOne(id) {
  const store = getProductsStore();
  const row = store.find((p) => p.id === Number(id));
  if (!row) throw new Error('Product not found');
  return row;
}

export function createOne(data) {
  const store = getProductsStore();
  const nextId = store.reduce((max, p) => Math.max(max, Number(p.id)), 0) + 1;
  const newRow = { id: nextId, ...data };
  setProductsStore([...store, newRow]);
  return newRow;
}

export async function updateOne(id, data) {
  const store = getProductsStore();
  const nid = Number(id);
  let updated = null;

  const next = store.map((p) => {
    if (p.id !== nid) return p;
    updated = { ...p, ...data, id: p.id };
    return updated;
  });

  if (!updated) throw new Error('Product not found');
  setProductsStore(next);
  return updated;
}

export async function deleteOne(id) {
  const store = getProductsStore();
  const nid = Number(id);
  const next = store.filter((p) => p.id !== nid);
  if (next.length === store.length) throw new Error('Product not found');
  setProductsStore(next);
}

export function validate(product) {
  const issues = [];
  if (!product.name) issues.push({ message: 'Name is required', path: ['name'] });
  if (!product.category) issues.push({ message: 'Category is required', path: ['category'] });
  if (!product.supplier) issues.push({ message: 'Supplier is required', path: ['supplier'] });

  if (product.price == null || product.price === '') {
    issues.push({ message: 'Price is required', path: ['price'] });
  } else if (Number(product.price) < 0) {
    issues.push({ message: 'Price must be positive', path: ['price'] });
  }
  return { issues };
}




