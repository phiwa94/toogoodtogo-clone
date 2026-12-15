
export const stores = [
  {
    id: '10000000-0000-4000-8000-000000000001',
    name: 'Vienna Bakery',
    description: 'Fresh bread and pastries',
    street: 'Mariahilfer Straße 20',
    postalCode: '1070',
    city: 'Vienna',
  },
  {
    id: '10000000-0000-4000-8000-000000000002',
    name: 'Green Kitchen',
    description: 'Fresh and healthy meals',
    street: 'Neubaugasse 15',
    postalCode: '1070',
    city: 'Vienna',
  },
  {
    id: '10000000-0000-4000-8000-000000000003',
    name: 'Fresh Market',
    description: 'Fresh fruit and vegetables',
    street: 'Landstraßer Hauptstraße 30',
    postalCode: '1030',
    city: 'Vienna',
  },
]

export const offers = [
  {
    id: '20000000-0000-4000-8000-000000000001',
    title: 'Bakery Surprise Bag',
    description: 'A delicious selection of bread, croissants and pastries.',
    price: 3.99,
    originalValue: 12.0,
    quantityAvailable: 4,
    pickupStart: '2026-12-16T17:00:00',
    pickupEnd: '2026-12-16T19:00:00',
    storeId: stores[0].id,
  },
  {
    id: '20000000-0000-4000-8000-000000000002',
    title: 'Lunch Surprise Bag',
    description: 'Enjoy a selection of fresh and healthy meals.',
    price: 4.99,
    originalValue: 15.0,
    quantityAvailable: 3,
    pickupStart: '2026-12-16T15:00:00',
    pickupEnd: '2026-12-16T17:00:00',
    storeId: stores[1].id,
  },
  {
    id: '20000000-0000-4000-8000-000000000003',
    title: 'Fruit & Vegetable Bag',
    description: 'A colourful mix of fresh seasonal produce.',
    price: 3.49,
    originalValue: 10.5,
    quantityAvailable: 5,
    pickupStart: '2026-12-16T18:00:00',
    pickupEnd: '2026-12-16T20:00:00',
    storeId: stores[2].id,
  },
]

export const offerPresentation = {
  [offers[0].id]: {
    image: '/bakery.jpg',
    category: 'Bakery',
  },
  [offers[1].id]: {
    image: '/restaurant.jpg',
    category: 'Restaurants',
  },
  [offers[2].id]: {
    image: '/groceries.jpg',
    category: 'Groceries',
  },
}
