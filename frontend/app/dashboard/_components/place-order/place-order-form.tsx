"use client";

import { Button } from "@/components/ui/button";
import {
  Card,
  CardContent,
  CardFooter,
  CardHeader,
  CardTitle,
} from "@/components/ui/card";
import {
  Field,
  FieldDescription,
  FieldError,
  FieldGroup,
  FieldLabel,
} from "@/components/ui/field";
import { zodResolver } from "@hookform/resolvers/zod";
import { cn } from "cn";
import { Controller, useForm } from "react-hook-form";
import { z } from "zod";
import { Input } from "@/components/ui/input";
import { OrderSide } from "@/features/order/types";

const formSchema = z.object({
  tradeSide: z.enum(OrderSide),
  quantity: z.number().min(1).nullable(),
  price: z.number().min(0).nullable(),
});

export default function PlaceOrderForm() {
  const { control, handleSubmit } = useForm<z.infer<typeof formSchema>>({
    resolver: zodResolver(formSchema),
    defaultValues: {
      tradeSide: OrderSide.BUY,
      quantity: null,
      price: null,
    },
    mode: "onBlur",
  });

  const onSubmit = () => {};

  return (
    <Card className="border-border">
      <CardHeader>
        <CardTitle className="text-xs font-semibold text-muted-foreground uppercase">
          Place Order
        </CardTitle>

        <CardContent className="px-0 py-3">
          <form id="place-order-form" onSubmit={handleSubmit(onSubmit)}>
            <FieldGroup>
              {/* Trade Side */}
              <Controller
                name="tradeSide"
                control={control}
                render={({ field }) => (
                  <Field
                    orientation="horizontal"
                    className="grid grid-cols-2 gap-2"
                  >
                    <Button
                      type="button"
                      variant={
                        field.value === OrderSide.BUY ? "default" : "outline"
                      }
                      className={cn(
                        "py-2 rounded-md h-8 text-xs font-semibold uppercase text-muted-foreground",
                        field.value === OrderSide.BUY &&
                          "bg-buy text-white hover:bg-buy/90",
                      )}
                      onClick={() => field.onChange(OrderSide.BUY)}
                    >
                      Buy
                    </Button>
                    <Button
                      type="button"
                      variant={
                        field.value === OrderSide.SELL ? "default" : "outline"
                      }
                      className={cn(
                        "py-2 rounded-md h-8 text-xs font-semibold uppercase text-muted-foreground",
                        field.value === OrderSide.SELL &&
                          "bg-sell text-white hover:bg-sell/90",
                      )}
                      onClick={() => field.onChange(OrderSide.SELL)}
                    >
                      Sell
                    </Button>
                  </Field>
                )}
              />

              {/* Quantity */}
              <Controller
                name="quantity"
                control={control}
                render={({ field, fieldState }) => (
                  <Field>
                    <FieldLabel className="text-xs font-medium text-muted-foreground">
                      Quantity
                    </FieldLabel>
                    <Input
                      {...field}
                      value={field.value ?? ""}
                      id="place-order-quantity"
                      type="number"
                      min={1}
                      className="border-border bg-secondary text-xs font-normal text-muted-foreground"
                      autoComplete="off"
                    />

                    {/* TODO: style error message */}
                    {fieldState.invalid && (
                      <FieldError errors={[fieldState.error]} />
                    )}
                  </Field>
                )}
              />

              {/* Price */}
              <Controller
                name="price"
                control={control}
                render={({ field, fieldState }) => (
                  <Field>
                    <FieldLabel className="text-xs font-medium text-muted-foreground">
                      Price
                    </FieldLabel>
                    <Input
                      {...field}
                      value={field.value ?? ""}
                      id="place-order-quantity"
                      type="number"
                      min={1}
                      className="border-border bg-secondary text-xs font-normal text-muted-foreground"
                      autoComplete="off"
                    />

                    {/* TODO: style error message */}
                    {fieldState.invalid && (
                      <FieldError errors={[fieldState.error]} />
                    )}
                  </Field>
                )}
              />
            </FieldGroup>
          </form>
        </CardContent>

        <CardFooter className="border-t-0 pt-0 px-0">
          <Field className="flex gap-3">
            <Button
              type="submit"
              className="py-2 rounded-md w-full text-xs bg-primary font-semibold cursor-pointer"
            >
              Place Order
            </Button>
            <FieldDescription className="text-[10px] font-normal text-muted-foreground">
              Symbol fixed: AAPL - limit only
            </FieldDescription>
          </Field>
        </CardFooter>
      </CardHeader>
    </Card>
  );
}
